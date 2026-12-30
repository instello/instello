package in.instello.module.admission.service;

import in.instello.common.address.Address;
import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.academicYear.AcademicYear;
import in.instello.module.academicYear.AcademicYearService;
import in.instello.module.admission.dto.AdmissionApplication.AdmissionApplicationActionResponse;
import in.instello.module.admission.dto.AdmissionApplication.AdmissionApplicationDetailResponse;
import in.instello.module.admission.dto.AdmissionApplication.AdmissionApplicationListResponse;
import in.instello.module.admission.dto.AdmissionApplication.ApplicantApplicationFormPreviewResponse;
import in.instello.module.admission.dto.AdmissionApplication.ApplicationFormLinkQueuedResponse;
import in.instello.module.admission.dto.AdmissionApplication.CheckApplicantEmailRequest;
import in.instello.module.admission.dto.AdmissionApplication.CheckApplicantEmailResponse;
import in.instello.module.admission.dto.AdmissionApplication.CreateApplicationFormLinkRequest;
import in.instello.module.admission.dto.AdmissionApplication.MarkAdmissionApplicationReviewedRequest;
import in.instello.module.admission.dto.AdmissionApplication.MarkAdmissionApplicationReviewedResponse;
import in.instello.module.admission.dto.AdmissionApplication.StaffAdmissionApplicationFormResponse;
import in.instello.module.admission.dto.AdmissionApplication.SubmitApplicantApplicationRequest;
import in.instello.module.admission.dto.AdmissionApplication.SubmitStaffApplicationRequest;
import in.instello.module.admission.dto.AdmissionApplication.UpdateAdmissionApplicationRequest;
import in.instello.module.admission.entity.AdmissionApplication;
import in.instello.module.admission.entity.AdmissionApplication.Status;
import in.instello.module.admission.entity.AdmissionApplication.SubmittedByType;
import in.instello.module.admission.entity.AdmissionApplicationFormLink;
import in.instello.module.admission.entity.AdmissionCasteCategory;
import in.instello.module.admission.entity.AdmissionCategory;
import in.instello.module.admission.entity.AdmissionEntryType;
import in.instello.module.admission.entity.ApplicationAnswer;
import in.instello.module.admission.entity.ApplicationForm;
import in.instello.module.admission.entity.FieldGroup;
import in.instello.module.admission.repository.AdmissionApplicationFormLinkRepository;
import in.instello.module.admission.repository.AdmissionApplicationRepository;
import in.instello.module.admission.repository.AdmissionCasteCategoryRepository;
import in.instello.module.admission.repository.ApplicationAnswerRepository;
import in.instello.module.admission.repository.ApplicationFormRepository;
import in.instello.module.admission.repository.IntakeRepository;
import in.instello.module.institution.InstitutionService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.program.Program;
import in.instello.module.program.ProgramRepository;
import in.instello.module.program.ProgramService;
import in.instello.module.user.entity.User;
import in.instello.module.user.repository.UserRepository;
import in.instello.notification.email.EmailTemplateService;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.hibernate.exception.ConstraintViolationException;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class AdmissionApplicationService {

  private static final int TOKEN_BYTES = 32;
  private static final Duration APPLICATION_FORM_LINK_TTL = Duration.ofDays(1);
  private static final SecureRandom SECURE_RANDOM = new SecureRandom();

  private final InstitutionService institutionService;
  private final AcademicYearService academicYearService;
  private final ProgramService programService;
  private final ProgramRepository programRepository;
  private final AdmissionApplicationRepository admissionApplicationRepository;
  private final AdmissionApplicationFormLinkRepository admissionApplicationFormLinkRepository;
  private final ApplicationAnswerRepository applicationAnswerRepository;
  private final ApplicationFormRepository applicationFormRepository;
  private final AdmissionEntryTypeService admissionEntryTypeService;
  private final AdmissionCategoryService admissionCategoryService;
  private final AdmissionCasteCategoryRepository admissionCasteCategoryRepository;
  private final IntakeRepository intakeRepository;
  private final UserRepository userRepository;
  private final String applicationFormAcceptUrl;
  private final EmailTemplateService emailTemplateService;

  public AdmissionApplicationService(
      InstitutionService institutionService,
      AcademicYearService academicYearService,
      ProgramService programService,
      ProgramRepository programRepository,
      AdmissionApplicationRepository admissionApplicationRepository,
      AdmissionApplicationFormLinkRepository admissionApplicationFormLinkRepository,
      ApplicationAnswerRepository applicationAnswerRepository,
      ApplicationFormRepository applicationFormRepository,
      AdmissionEntryTypeService admissionEntryTypeService,
      AdmissionCategoryService admissionCategoryService,
      AdmissionCasteCategoryRepository admissionCasteCategoryRepository,
      IntakeRepository intakeRepository,
      UserRepository userRepository,
      @Value("${instello.admission.application-form-link.accept-url}")
          String applicationFormAcceptUrl,
      EmailTemplateService emailTemplateService) {
    this.institutionService = institutionService;
    this.academicYearService = academicYearService;
    this.programService = programService;
    this.programRepository = programRepository;
    this.admissionApplicationRepository = admissionApplicationRepository;
    this.admissionApplicationFormLinkRepository = admissionApplicationFormLinkRepository;
    this.applicationAnswerRepository = applicationAnswerRepository;
    this.applicationFormRepository = applicationFormRepository;
    this.admissionEntryTypeService = admissionEntryTypeService;
    this.admissionCategoryService = admissionCategoryService;
    this.admissionCasteCategoryRepository = admissionCasteCategoryRepository;
    this.intakeRepository = intakeRepository;
    this.userRepository = userRepository;
    this.applicationFormAcceptUrl = applicationFormAcceptUrl;
    this.emailTemplateService = emailTemplateService;
  }

  @Transactional
  public CheckApplicantEmailResponse checkApplicantEmailForAcademicYear(
      String institutionIdentifier,
      String academicYearIdentifier,
      CheckApplicantEmailRequest checkApplicantEmailRequest) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    AcademicYear academicYear =
        academicYearService.findOrThrow(institution, academicYearIdentifier);

    String email = checkApplicantEmailRequest.email().strip().toLowerCase(Locale.ROOT);
    var existingApplication =
        admissionApplicationRepository.findByInstitutionAndAcademicYearAndEmailIgnoreCase(
            institution, academicYear, email);
    if (existingApplication.isEmpty()) {
      return new CheckApplicantEmailResponse(true, null, null, null);
    }

    AdmissionApplication application = existingApplication.get();
    return new CheckApplicantEmailResponse(
        false,
        application.getApplicationNumber().toUpperCase(Locale.ROOT),
        application.getInstitution().getName(),
        application.getProgram().getName());
  }

  @Transactional
  public ApplicationFormLinkQueuedResponse createApplicantApplicationLink(
      String institutionIdentifier,
      String programIdentifier,
      String academicYearIdentifier,
      String idempotencyKey,
      CreateApplicationFormLinkRequest request) {
    String key = idempotencyKey == null ? "" : idempotencyKey.strip();
    if (key.isEmpty() || key.length() > 128) {
      throw new BadRequestException("Idempotency key must contain 1 to 128 characters");
    }
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    Program program = programService.findOrThrow(institutionIdentifier, programIdentifier);
    if (program.isArchive()) {
      throw new ConflictException("Archived programs cannot accept applications");
    }
    AcademicYear academicYear =
        academicYearService.findOrThrow(institution, academicYearIdentifier);
    if (academicYear.getStatus() == AcademicYear.Status.COMPLETED) {
      throw new ConflictException("Applications cannot be submitted for a completed academic year");
    }

    String email = request.email().strip().toLowerCase(Locale.ROOT);
    if (admissionApplicationRepository
        .findByInstitutionAndAcademicYearAndEmailIgnoreCase(institution, academicYear, email)
        .isPresent()) {
      throw new ConflictException("An application already exists for this email and academic year");
    }

    AdmissionEntryType entryType =
        admissionEntryTypeService.findActiveOrThrow(institution, request.entryType());
    var admissionCategory =
        admissionCategoryService.findActiveOrThrow(institution, request.admissionCategory());
    AdmissionCasteCategory casteCategory =
        findActiveCasteCategoryOrThrow(request.admissionCasteCategory().strip());
    if (!intakeRepository.existsByProgramAndAcademicYearAndAdmissionCategory(
        program, academicYear, admissionCategory)) {
      throw new ConflictException("The selected category has no intake for this program and year");
    }

    String rawToken = generateApplicationFormToken();
    String tokenHash = hashApplicationFormToken(rawToken);
    Instant expiresAt = Instant.now().plus(APPLICATION_FORM_LINK_TTL);
    var existingLink = admissionApplicationFormLinkRepository.findByEmailIgnoreCaseForUpdate(email);
    AdmissionApplicationFormLink formLink;
    if (existingLink.isPresent()) {
      formLink = existingLink.get();
      if (formLink.getConsumedAt() != null) {
        throw new ConflictException("This email already used its application form link");
      }
      if (key.equals(formLink.getLastIdempotencyKey())) {
        if (sameLinkSelection(
                formLink,
                institution,
                program,
                academicYear,
                entryType,
                admissionCategory,
                casteCategory)
            && formLink.getExpiresAt().isAfter(Instant.now())) {
          return toFormLinkResponse(formLink, "ALREADY_SENT");
        }
      }

      formLink.setInstitution(institution);
      formLink.setProgram(program);
      formLink.setAcademicYear(academicYear);
      formLink.setEntryType(entryType);
      formLink.setAdmissionCategory(admissionCategory);
      formLink.setAdmissionCasteCategory(casteCategory);
      formLink.setTokenHash(tokenHash);
      formLink.setExpiresAt(expiresAt);
      formLink.setLastIdempotencyKey(key);
    } else {
      formLink =
          AdmissionApplicationFormLink.builder()
              .institution(institution)
              .program(program)
              .academicYear(academicYear)
              .entryType(entryType)
              .admissionCategory(admissionCategory)
              .admissionCasteCategory(casteCategory)
              .email(email)
              .tokenHash(tokenHash)
              .expiresAt(expiresAt)
              .lastIdempotencyKey(key)
              .build();
    }

    try {
      formLink = admissionApplicationFormLinkRepository.saveAndFlush(formLink);
    } catch (DataIntegrityViolationException exception) {
      throw new ConflictException("An application form link already exists for this email");
    }

    String formUrl =
        UriComponentsBuilder.fromUriString(applicationFormAcceptUrl)
            .queryParam("institution", institution.getSlug())
            .queryParam("program", program.getAlias())
            .queryParam("academicYear", academicYear.getAcademicYear())
            .queryParam("token", rawToken)
            .build()
            .toUriString();
    emailTemplateService.sendApplicationFormLink(
        email,
        institution.getName(),
        program.getName(),
        Integer.toString(academicYear.getAcademicYear()),
        admissionCategory.getName(),
        entryType.getName(),
        casteCategory.getName(),
        formUrl,
        expiresAt.toString());

    return toFormLinkResponse(formLink, "SENT");
  }

  @Transactional(readOnly = true)
  public StaffAdmissionApplicationFormResponse getStaffApplicationForm(
      String institutionIdentifier,
      String programIdentifier,
      String academicYearIdentifier,
      String entryTypeIdentifier,
      String admissionCategoryIdentifier,
      String casteCategoryIdentifier) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    Program program = programService.findOrThrow(institutionIdentifier, programIdentifier);
    AcademicYear academicYear =
        academicYearService.findOrThrow(institution, academicYearIdentifier);
    if (program.isArchive()) {
      throw new ConflictException("Archived programs cannot accept applications");
    }
    if (academicYear.getStatus() == AcademicYear.Status.COMPLETED) {
      throw new ConflictException("Applications cannot be submitted for a completed academic year");
    }

    AdmissionEntryType entryType =
        admissionEntryTypeService.findActiveOrThrow(institution, entryTypeIdentifier.strip());
    var admissionCategory =
        admissionCategoryService.findActiveOrThrow(
            institution, admissionCategoryIdentifier.strip());
    AdmissionCasteCategory casteCategory =
        findActiveCasteCategoryOrThrow(casteCategoryIdentifier.strip());
    if (!intakeRepository.existsByProgramAndAcademicYearAndAdmissionCategory(
        program, academicYear, admissionCategory)) {
      throw new ConflictException("The selected category has no intake for this program and year");
    }

    return new StaffAdmissionApplicationFormResponse(
        institution.getCode(),
        program.getAlias(),
        academicYear.getLabel(),
        entryType.getName().toUpperCase(Locale.ROOT),
        admissionCategory.getName(),
        casteCategory.getName(),
        buildStaffApplicationFormGroups(institution));
  }

  @Transactional(readOnly = true)
  public ApplicantApplicationFormPreviewResponse previewApplicantForm(String token) {
    AdmissionApplicationFormLink formLink = findActiveFormLinkOrThrow(token, false);
    return new ApplicantApplicationFormPreviewResponse(
        formLink.getInstitution().getName(),
        formLink.getProgram().getName(),
        formLink.getEntryType().getName(),
        Integer.toString(formLink.getAcademicYear().getAcademicYear()),
        buildApplicantApplicationFormGroups(formLink.getInstitution()),
        formLink.getExpiresAt(),
        formLink.getEmail(),
        formLink.getAdmissionCategory().getName(),
        formLink.getAdmissionCasteCategory().getName());
  }

  private List<AdmissionApplicationDetailResponse.FormGroup> buildApplicationDetailGroups(
      AdmissionApplication application) {
    Map<String, Object> fixedAnswers = new HashMap<>();
    fixedAnswers.put("email", application.getEmail());
    fixedAnswers.put("student.firstName", application.getFirstName());
    fixedAnswers.put("student.lastName", application.getLastName());
    fixedAnswers.put("student.dateOfBirth", application.getDateOfBirth());
    fixedAnswers.put("student.gender", application.getGender());
    fixedAnswers.put("student.primaryPhoneNumber", application.getPrimaryPhone());
    fixedAnswers.put("student.secondaryPhoneNumber", application.getSecondaryPhone());
    var savedAddress = application.getAddress();
    fixedAnswers.put(
        "student.address",
        new AdmissionApplicationDetailResponse.Address(
            savedAddress.getLineOne(),
            savedAddress.getLineTwo(),
            savedAddress.getCity(),
            savedAddress.getState(),
            savedAddress.getPostalCode(),
            savedAddress.getCountry()));
    fixedAnswers.put("student.aadhaarNumber", application.getAadhaarNumber());
    fixedAnswers.put("student.panNumber", application.getPanNumber());
    fixedAnswers.put("mother.firstName", application.getMotherFirstName());
    fixedAnswers.put("mother.lastName", application.getMotherLastName());
    fixedAnswers.put("mother.primaryPhoneNumber", application.getMotherPrimaryPhone());
    fixedAnswers.put("mother.secondaryPhoneNumber", application.getMotherSecondaryPhone());
    fixedAnswers.put("father.firstName", application.getFatherFirstName());
    fixedAnswers.put("father.lastName", application.getFatherLastName());
    fixedAnswers.put("father.primaryPhoneNumber", application.getFatherPrimaryPhone());
    fixedAnswers.put("father.secondaryPhoneNumber", application.getFatherSecondaryPhone());
    fixedAnswers.put("hostelRequired", application.isHostelRequired());
    fixedAnswers.put("transportationRequired", application.isTransportationRequired());

    Map<String, Object> customAnswers = new HashMap<>();
    for (ApplicationAnswer answer : application.getAnswers()) {
      Object value =
          answer.getAnswerValues() != null
              ? answer.getAnswerValues()
              : answer.getAnswerNumber() != null
                  ? answer.getAnswerNumber()
                  : answer.getAnswerText();
      customAnswers.put(answer.getFieldId().getKey(), value);
    }

    return buildApplicantApplicationFormGroups(application.getInstitution()).stream()
        .map(
            group -> {
              Map<String, Object> groupAnswers =
                  group.fieldNamespace().equals("CUSTOM") ? customAnswers : fixedAnswers;
              List<AdmissionApplicationDetailResponse.GroupField> fields =
                  group.groupFields().stream()
                      .map(
                          field ->
                              new AdmissionApplicationDetailResponse.GroupField(
                                  field.key(),
                                  field.label(),
                                  field.type(),
                                  field.required(),
                                  field.displayOrder(),
                                  field.options(),
                                  field.defaultValue(),
                                  groupAnswers.get(field.key())))
                      .toList();
              return new AdmissionApplicationDetailResponse.FormGroup(
                  group.groupKey(),
                  group.groupLabel(),
                  group.fieldNamespace(),
                  group.groupDescription(),
                  fields);
            })
        .toList();
  }

  private List<ApplicantApplicationFormPreviewResponse.FormGroup>
      buildApplicantApplicationFormGroups(Institution institution) {
    List<ApplicantApplicationFormPreviewResponse.FormGroup> groups = new ArrayList<>();
    groups.add(
        new ApplicantApplicationFormPreviewResponse.FormGroup(
            "personal-info",
            "Personal Info",
            "FIXED",
            "Enter the applicant's personal information.",
            List.of(
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "email", "Email", "EMAIL", true),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "student.firstName", "First name", "TEXT", true),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "student.lastName", "Last name", "TEXT", true),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "student.dateOfBirth", "Date of birth", "DATE", true),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "student.gender",
                    "Gender",
                    "SINGLE_OPTION",
                    true,
                    null,
                    List.of("FEMALE", "MALE", "OTHER"),
                    null),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "student.primaryPhoneNumber", "Primary phone number", "PHONE", true),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "student.secondaryPhoneNumber", "Secondary phone number", "PHONE", false),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "student.address", "Address", "ADDRESS", true),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "student.aadhaarNumber", "Aadhaar number", "TEXT", false),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "student.panNumber", "PAN number", "TEXT", false))));
    groups.add(
        new ApplicantApplicationFormPreviewResponse.FormGroup(
            "parent-guardian-info",
            "Parent or guardian information",
            "FIXED",
            "At least one parent's primary phone number is required.",
            List.of(
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "mother.firstName", "Mother's first name", "TEXT", true),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "mother.lastName", "Mother's last name", "TEXT", true),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "mother.primaryPhoneNumber", "Mother's primary phone number", "PHONE", false),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "mother.secondaryPhoneNumber",
                    "Mother's secondary phone number",
                    "PHONE",
                    false),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "father.firstName", "Father's first name", "TEXT", true),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "father.lastName", "Father's last name", "TEXT", true),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "father.primaryPhoneNumber", "Father's primary phone number", "PHONE", false),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "father.secondaryPhoneNumber",
                    "Father's secondary phone number",
                    "PHONE",
                    false))));
    groups.add(
        new ApplicantApplicationFormPreviewResponse.FormGroup(
            "service-preferences",
            "Service preferences",
            "FIXED",
            "Choose whether the applicant requires hostel or transportation.",
            List.of(
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "hostelRequired", "Hostel required", "BOOLEAN", true, null, null, false),
                new ApplicantApplicationFormPreviewResponse.GroupField(
                    "transportationRequired",
                    "Transportation required",
                    "BOOLEAN",
                    true,
                    null,
                    null,
                    false))));

    List<ApplicationForm> activeFields =
        applicationFormRepository.findActiveFieldsByInstitution(
            institution, FieldGroup.Status.ACTIVE, ApplicationForm.Status.ACTIVE);
    Map<String, List<ApplicationForm>> fieldsByGroup = new LinkedHashMap<>();
    for (ApplicationForm field : activeFields) {
      fieldsByGroup
          .computeIfAbsent(field.getFieldGroup().getId(), ignored -> new ArrayList<>())
          .add(field);
    }
    for (List<ApplicationForm> groupFields : fieldsByGroup.values()) {
      FieldGroup group = groupFields.getFirst().getFieldGroup();
      List<ApplicantApplicationFormPreviewResponse.GroupField> fields =
          groupFields.stream()
              .map(
                  field ->
                      new ApplicantApplicationFormPreviewResponse.GroupField(
                          field.getKey(),
                          field.getName(),
                          field.getFieldType().name(),
                          field.isRequired(),
                          field.getDisplayOrder(),
                          field.getOptions().isEmpty() ? null : field.getOptions(),
                          null))
              .toList();
      groups.add(
          new ApplicantApplicationFormPreviewResponse.FormGroup(
              group.getKey(), group.getName(), "CUSTOM", group.getDescription(), fields));
    }
    return groups;
  }

  private List<StaffAdmissionApplicationFormResponse.FormGroup> buildStaffApplicationFormGroups(
      Institution institution) {
    List<StaffAdmissionApplicationFormResponse.FormGroup> groups = new ArrayList<>();
    groups.add(
        new StaffAdmissionApplicationFormResponse.FormGroup(
            "personal-info",
            "Personal Info",
            "FIXED",
            "Enter the applicant's personal information.",
            List.of(
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "email", "Email", "EMAIL", true),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "firstName", "First name", "TEXT", true),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "lastName", "Last name", "TEXT", true),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "dateOfBirth", "Date of birth", "DATE", true),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "gender",
                    "Gender",
                    "SINGLE_OPTION",
                    true,
                    null,
                    List.of("FEMALE", "MALE", "OTHER"),
                    null),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "primaryPhoneNumber", "Primary phone number", "PHONE", true),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "secondaryPhoneNumber", "Secondary phone number", "PHONE", false),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "address", "Address", "ADDRESS", true),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "aadhaarNumber", "Aadhaar number", "TEXT", false),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "panNumber", "PAN number", "TEXT", false))));
    groups.add(
        new StaffAdmissionApplicationFormResponse.FormGroup(
            "parent-guardian-info",
            "Parent or guardian information",
            "FIXED",
            "At least one parent's primary phone number is required.",
            List.of(
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "motherFirstName", "Mother's first name", "TEXT", true),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "motherLastName", "Mother's last name", "TEXT", true),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "motherPrimaryPhoneNumber", "Mother's primary phone number", "PHONE", false),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "motherSecondaryPhoneNumber",
                    "Mother's secondary phone number",
                    "PHONE",
                    false),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "fatherFirstName", "Father's first name", "TEXT", true),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "fatherLastName", "Father's last name", "TEXT", true),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "fatherPrimaryPhoneNumber", "Father's primary phone number", "PHONE", false),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "fatherSecondaryPhoneNumber",
                    "Father's secondary phone number",
                    "PHONE",
                    false))));
    groups.add(
        new StaffAdmissionApplicationFormResponse.FormGroup(
            "service-preferences",
            "Service preferences",
            "FIXED",
            "Choose whether the applicant requires hostel or transportation.",
            List.of(
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "hostelRequired", "Hostel required", "BOOLEAN", true, null, null, false),
                new StaffAdmissionApplicationFormResponse.GroupField(
                    "transportationRequired",
                    "Transportation required",
                    "BOOLEAN",
                    true,
                    null,
                    null,
                    false))));

    List<ApplicationForm> activeFields =
        applicationFormRepository.findActiveFieldsByInstitution(
            institution, FieldGroup.Status.ACTIVE, ApplicationForm.Status.ACTIVE);
    Map<String, List<ApplicationForm>> fieldsByGroup = new LinkedHashMap<>();
    for (ApplicationForm field : activeFields) {
      fieldsByGroup
          .computeIfAbsent(field.getFieldGroup().getId(), ignored -> new ArrayList<>())
          .add(field);
    }
    for (List<ApplicationForm> groupFields : fieldsByGroup.values()) {
      FieldGroup group = groupFields.getFirst().getFieldGroup();
      List<StaffAdmissionApplicationFormResponse.GroupField> fields =
          groupFields.stream()
              .map(
                  field ->
                      new StaffAdmissionApplicationFormResponse.GroupField(
                          field.getKey(),
                          field.getName(),
                          switch (field.getFieldType()) {
                            case ALPHABETS -> "TEXT";
                            case DIGIT -> "DIGIT";
                            case DOUBLE -> "DOUBLE";
                            case SINGLE_SELECT -> "SINGLE_OPTION";
                            case MULTI_SELECT -> "MULTIPLE_OPTIONS";
                          },
                          field.isRequired(),
                          field.getDisplayOrder(),
                          field.getOptions().isEmpty() ? null : field.getOptions(),
                          null))
              .toList();
      groups.add(
          new StaffAdmissionApplicationFormResponse.FormGroup(
              group.getKey(), group.getName(), "CUSTOM", group.getDescription(), fields));
    }
    return groups;
  }

  @Transactional
  public AdmissionApplicationActionResponse submitApplicantApplication(
      String token, SubmitApplicantApplicationRequest request) {
    AdmissionApplicationFormLink formLink = findActiveFormLinkOrThrow(token, true);
    Institution institution = formLink.getInstitution();
    Program program = formLink.getProgram();
    AcademicYear academicYear = formLink.getAcademicYear();
    SubmitApplicantApplicationRequest.FixedAnswers fixed = request.answers().fixed();
    String email = formLink.getEmail();
    if (admissionApplicationRepository
        .findByInstitutionAndAcademicYearAndEmailIgnoreCase(institution, academicYear, email)
        .isPresent()) {
      throw new ConflictException("An application already exists for this email and academic year");
    }

    if (program.isArchive()) {
      throw new ConflictException("Archived programs cannot accept applications");
    }
    if (academicYear.getStatus() == AcademicYear.Status.COMPLETED) {
      throw new ConflictException("Applications cannot be submitted for a completed academic year");
    }
    if (!intakeRepository.existsByProgramAndAcademicYearAndAdmissionCategory(
        program, academicYear, formLink.getAdmissionCategory())) {
      throw new ConflictException("The selected category has no intake for this program and year");
    }

    String panNumber = fixed.panNumber();
    if (panNumber != null) {
      panNumber = panNumber.strip().toUpperCase(Locale.ROOT);
    }
    String aadhaarNumber = fixed.aadhaarNumber();
    if (aadhaarNumber != null) {
      aadhaarNumber = aadhaarNumber.replaceAll("\\s", "");
    }
    Instant submittedAt = Instant.now();
    String applicationNumber = generateApplicationNumber(institution, program, academicYear);
    AdmissionApplication application =
        AdmissionApplication.builder()
            .institution(institution)
            .program(program)
            .academicYear(academicYear)
            .entryType(formLink.getEntryType())
            .targetAcademicStage(formLink.getEntryType().getAcademicStage())
            .admissionCategory(formLink.getAdmissionCategory())
            .admissionCasteCategory(formLink.getAdmissionCasteCategory())
            .applicationNumber(applicationNumber)
            .email(email)
            .firstName(fixed.firstName().strip())
            .lastName(fixed.lastName().strip())
            .dateOfBirth(fixed.dateOfBirth())
            .gender(fixed.gender().strip())
            .primaryPhone(fixed.primaryPhoneNumber().strip())
            .secondaryPhone(blankToNull(fixed.secondaryPhoneNumber()))
            .fatherFirstName(fixed.fatherFirstName().strip())
            .fatherLastName(fixed.fatherLastName().strip())
            .fatherPrimaryPhone(blankToNull(fixed.fatherPrimaryPhoneNumber()))
            .fatherSecondaryPhone(blankToNull(fixed.fatherSecondaryPhoneNumber()))
            .motherFirstName(fixed.motherFirstName().strip())
            .motherLastName(fixed.motherLastName().strip())
            .motherPrimaryPhone(blankToNull(fixed.motherPrimaryPhoneNumber()))
            .motherSecondaryPhone(blankToNull(fixed.motherSecondaryPhoneNumber()))
            .address(fixed.address().toAddress())
            .aadhaarNumber(aadhaarNumber == null || aadhaarNumber.isBlank() ? null : aadhaarNumber)
            .panNumber(panNumber == null || panNumber.isBlank() ? null : panNumber)
            .hostelRequired(fixed.hostelRequired())
            .transportationRequired(fixed.transportationRequired())
            .status(Status.REQUIRE_REVIEW)
            .submittedByType(SubmittedByType.APPLICANT)
            .submittedAt(submittedAt)
            .build();

    AdmissionApplication savedApplication = saveApplicationOrThrowDuplicate(application);

    List<ApplicationAnswer> answers =
        buildApplicationAnswers(savedApplication, institution, request.answers().custom());
    applicationAnswerRepository.saveAll(answers);
    formLink.setConsumedAt(submittedAt);
    admissionApplicationFormLinkRepository.save(formLink);

    return toApplicationActionResponse(savedApplication);
  }

  @Transactional(readOnly = true)
  public AdmissionApplicationDetailResponse getApplication(
      String institutionIdentifier, String academicYearIdentifier, String applicationIdentifier) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    AcademicYear academicYear =
        academicYearService.findOrThrow(institution, academicYearIdentifier);
    AdmissionApplication application =
        findApplicationOrThrow(institution, academicYear, applicationIdentifier);
    return AdmissionApplicationDetailResponse.from(
        application, buildApplicationDetailGroups(application));
  }

  @Transactional(readOnly = true)
  public AdmissionApplicationListResponse listApplications(
      String institutionIdentifier,
      String programIdentifier,
      String academicYearIdentifier,
      @Nullable String status,
      @Nullable String entryType,
      @Nullable String admissionCategory,
      @Nullable String admissionCasteCategory,
      @Nullable Boolean published,
      @Nullable String search,
      int page,
      int size) {

    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    Program program = programService.findOrThrow(institutionIdentifier, programIdentifier);
    AcademicYear academicYear =
        academicYearService.findOrThrow(institution, academicYearIdentifier);

    @Nullable Status statusFilter = null;
    if (status != null && !status.isBlank()) {
      try {
        statusFilter = Status.valueOf(status.strip().toUpperCase(Locale.ROOT));
      } catch (IllegalArgumentException exception) {
        throw new BadRequestException("Application status is invalid");
      }
    }
    @Nullable String entryTypeFilter =
        entryType == null || entryType.isBlank()
            ? null
            : entryType.strip().toLowerCase(Locale.ROOT);
    @Nullable String admissionCategoryFilter =
        admissionCategory == null || admissionCategory.isBlank()
            ? null
            : admissionCategory.strip().toLowerCase(Locale.ROOT);
    @Nullable String casteCategoryFilter =
        admissionCasteCategory == null || admissionCasteCategory.isBlank()
            ? null
            : admissionCasteCategory.strip().toLowerCase(Locale.ROOT);
    @Nullable String searchFilter =
        search == null || search.isBlank()
            ? null
            : "%" + search.strip().toLowerCase(Locale.ROOT) + "%";

    Page<AdmissionApplication> applicationPage =
        admissionApplicationRepository.findApplications(
            institution,
            program,
            academicYear,
            statusFilter,
            entryTypeFilter,
            admissionCategoryFilter,
            casteCategoryFilter,
            published,
            searchFilter,
            PageRequest.of(page, size));
    List<AdmissionApplicationListResponse.Item> items =
        applicationPage.getContent().stream()
            .map(AdmissionApplicationListResponse.Item::from)
            .toList();
    return new AdmissionApplicationListResponse(
        items, page, size, applicationPage.getTotalElements());
  }

  @Transactional
  public AdmissionApplicationActionResponse updateApplication(
      String institutionIdentifier,
      String programIdentifier,
      String academicYearIdentifier,
      String applicationIdentifier,
      UpdateAdmissionApplicationRequest request) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    Program currentProgram = programService.findOrThrow(institutionIdentifier, programIdentifier);
    AcademicYear currentAcademicYear =
        academicYearService.findOrThrow(institution, academicYearIdentifier);
    AdmissionApplication application =
        findApplicationOrThrow(
            institution, currentProgram, currentAcademicYear, applicationIdentifier);

    if (application.getStatus() != Status.REQUIRE_REVIEW
        && application.getStatus() != Status.UNAPPROVED) {
      throw new ConflictException("Application details cannot be corrected in the current status");
    }

    Program program = application.getProgram();
    if (request.program() != null) {
      program = programService.findOrThrow(institutionIdentifier, request.program().strip());
      if (program.isArchive()) {
        throw new ConflictException("Archived programs cannot accept applications");
      }
    }

    AcademicYear academicYear = application.getAcademicYear();
    if (request.academicYear() != null) {
      academicYear = academicYearService.findOrThrow(institution, request.academicYear().strip());
      if (academicYear.getStatus() == AcademicYear.Status.COMPLETED) {
        throw new ConflictException("Applications cannot be moved to a completed academic year");
      }
    }

    String email = application.getEmail();
    if (request.answers() != null
        && request.answers().fixed() != null
        && request.answers().fixed().email() != null) {
      email = request.answers().fixed().email().strip().toLowerCase(Locale.ROOT);
    }
    if (!application.getAcademicYear().getId().equals(academicYear.getId())
        || !application.getEmail().equalsIgnoreCase(email)) {
      var existingApplication =
          admissionApplicationRepository.findByInstitutionAndAcademicYearAndEmailIgnoreCase(
              institution, academicYear, email);
      if (existingApplication.isPresent()
          && !existingApplication.get().getId().equals(application.getId())) {
        throw new ConflictException(
            "An application already exists for this email and academic year");
      }
    }
    if (!application.getEmail().equalsIgnoreCase(email)) {
      application.setEmail(email);
      application.setEmailVerifiedAt(null);
    }

    if (request.entryType() != null) {
      AdmissionEntryType entryType =
          admissionEntryTypeService.findActiveOrThrow(institution, request.entryType().strip());
      application.setEntryType(entryType);
      application.setTargetAcademicStage(entryType.getAcademicStage());
    }

    var admissionCategory = application.getAdmissionCategory();
    if (request.admissionCategory() != null) {
      admissionCategory =
          admissionCategoryService.findActiveOrThrow(
              institution, request.admissionCategory().strip());
    }
    if (request.program() != null
        || request.academicYear() != null
        || request.admissionCategory() != null) {
      if (!intakeRepository.existsByProgramAndAcademicYearAndAdmissionCategory(
          program, academicYear, admissionCategory)) {
        throw new ConflictException(
            "The selected category has no intake for this program and year");
      }
    }

    application.setProgram(program);
    application.setAcademicYear(academicYear);
    application.setAdmissionCategory(admissionCategory);

    if (request.admissionCasteCategory() != null) {
      String casteIdentifier = request.admissionCasteCategory().strip();
      if (casteIdentifier.isEmpty()) {
        application.setAdmissionCasteCategory(null);
      } else {
        application.setAdmissionCasteCategory(findActiveCasteCategoryOrThrow(casteIdentifier));
      }
    }

    request.applyTo(application);
    if (request.counselledBy() != null) {
      String counsellorId = request.counselledBy().strip();
      application.setCounselledBy(
          counsellorId.isEmpty()
              ? null
              : userRepository
                  .findById(counsellorId)
                  .orElseThrow(() -> new ResourceNotFoundException("Counselling staff not found")));
    }

    if (request.answers() != null && request.answers().custom() != null) {
      updateApplicationAnswers(application, institution, request.answers().custom());
    }

    try {
      admissionApplicationRepository.saveAndFlush(application);
    } catch (DataIntegrityViolationException exception) {
      if (exception.getCause() instanceof ConstraintViolationException violation
          && "uk_admission_application_institution_year_email"
              .equals(violation.getConstraintName())) {
        throw new ConflictException(
            "An application already exists for this email and academic year");
      }
      throw exception;
    }

    AdmissionCasteCategory casteCategory = application.getAdmissionCasteCategory();
    return new AdmissionApplicationActionResponse(
        application.getId(),
        application.getApplicationNumber().toUpperCase(Locale.ROOT),
        application.getStatus().name(),
        application.getSubmittedByType() == null ? null : application.getSubmittedByType().name(),
        application.getSubmittedAt(),
        application.getReviewedAt(),
        application.getProgram().getAlias(),
        application.getAdmissionCategory().getName(),
        casteCategory == null ? null : casteCategory.getName(),
        null,
        application.isHostelRequired(),
        application.isTransportationRequired());
  }

  @Transactional
  public MarkAdmissionApplicationReviewedResponse markAdmissionApplicationReviewed(
      String institutionIdentifier,
      String programIdentifier,
      String academicYearIdentifier,
      String applicationIdentifier,
      MarkAdmissionApplicationReviewedRequest request,
      String reviewerEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    Program program = programService.findOrThrow(institutionIdentifier, programIdentifier);
    AcademicYear academicYear =
        academicYearService.findOrThrow(institution, academicYearIdentifier);
    AdmissionApplication application =
        findApplicationOrThrow(institution, program, academicYear, applicationIdentifier);
    if (application.getStatus() != Status.REQUIRE_REVIEW) {
      throw new ConflictException("Application is not awaiting review");
    }

    User reviewer =
        userRepository
            .findByEmailIgnoreCase(reviewerEmail.strip())
            .orElseThrow(() -> new ResourceNotFoundException("Reviewer not found"));
    Instant reviewedAt = Instant.now();
    application.setStatus(Status.UNAPPROVED);
    application.setReviewedBy(reviewer);
    application.setReviewedAt(reviewedAt);
    application.setUnapprovedBy(reviewer);
    application.setUnapprovedAt(reviewedAt);
    if (request.reviewNote() != null) {
      application.setReviewNote(blankToNull(request.reviewNote()));
    }
    admissionApplicationRepository.saveAndFlush(application);

    return new MarkAdmissionApplicationReviewedResponse(
        application.getApplicationNumber().toUpperCase(Locale.ROOT),
        application.getStatus().name(),
        reviewedAt);
  }

  @Transactional
  public Object submitStaffCreatedApplication(
      String institutionIdentifier,
      String programIdentifier,
      String academicYearIdentifier,
      SubmitStaffApplicationRequest request,
      String staffEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    AcademicYear academicYear =
        academicYearService.findOrThrow(institution, academicYearIdentifier);
    SubmitApplicantApplicationRequest.FixedAnswers fixed = request.answers().fixed();

    String email = request.email().strip().toLowerCase(Locale.ROOT);
    var existingApplication =
        admissionApplicationRepository.findByInstitutionAndAcademicYearAndEmailIgnoreCase(
            institution, academicYear, email);
    if (existingApplication.isPresent()) {
      AdmissionApplication application = existingApplication.get();
      return new CheckApplicantEmailResponse(
          false,
          application.getApplicationNumber().toUpperCase(Locale.ROOT),
          application.getInstitution().getName(),
          application.getProgram().getName());
    }

    Program program = programService.findOrThrow(institutionIdentifier, programIdentifier);
    if (program.isArchive()) {
      throw new ConflictException("Archived programs cannot accept applications");
    }

    if (academicYear.getStatus() == AcademicYear.Status.COMPLETED) {
      throw new ConflictException("Applications cannot be submitted for a completed academic year");
    }

    AdmissionEntryType entryType =
        admissionEntryTypeService.findActiveOrThrow(institution, request.entryType().strip());
    var admissionCategory =
        admissionCategoryService.findActiveOrThrow(
            institution, request.admissionCategory().strip());
    if (!intakeRepository.existsByProgramAndAcademicYearAndAdmissionCategory(
        program, academicYear, admissionCategory)) {
      throw new ConflictException("The selected category has no intake for this program and year");
    }

    String casteIdentifier = request.admissionCasteCategory().strip();
    AdmissionCasteCategory casteCategory = findActiveCasteCategoryOrThrow(casteIdentifier);

    User staff =
        userRepository
            .findByEmailIgnoreCase(staffEmail.strip())
            .orElseThrow(() -> new ResourceNotFoundException("Staff user not found"));
    @Nullable User counselledBy = null;
    if (request.counselledBy() != null) {
      counselledBy =
          userRepository
              .findById(request.counselledBy())
              .orElseThrow(() -> new ResourceNotFoundException("Counselling staff not found"));
    }
    Address address = fixed.address().toAddress();
    String panNumber = fixed.panNumber();
    if (panNumber != null) {
      panNumber = panNumber.toUpperCase(Locale.ROOT);
    }
    String aadhaarNumber = fixed.aadhaarNumber();
    if (aadhaarNumber != null) {
      aadhaarNumber = aadhaarNumber.replaceAll("\\s", "");
    }
    Instant submittedAt = Instant.now();

    String applicationNumber = generateApplicationNumber(institution, program, academicYear);
    AdmissionApplication application =
        AdmissionApplication.builder()
            .institution(institution)
            .program(program)
            .academicYear(academicYear)
            .entryType(entryType)
            .targetAcademicStage(entryType.getAcademicStage())
            .admissionCategory(admissionCategory)
            .admissionCasteCategory(casteCategory)
            .hostelRequired(fixed.hostelRequired())
            .transportationRequired(fixed.transportationRequired())
            .applicationNumber(applicationNumber)
            .email(email)
            .firstName(fixed.firstName().strip())
            .lastName(fixed.lastName().strip())
            .dateOfBirth(fixed.dateOfBirth())
            .gender(fixed.gender().strip())
            .primaryPhone(fixed.primaryPhoneNumber().strip())
            .secondaryPhone(fixed.secondaryPhoneNumber())
            .fatherFirstName(fixed.fatherFirstName().strip())
            .fatherLastName(fixed.fatherLastName().strip())
            .fatherPrimaryPhone(fixed.fatherPrimaryPhoneNumber())
            .fatherSecondaryPhone(fixed.fatherSecondaryPhoneNumber())
            .motherFirstName(fixed.motherFirstName().strip())
            .motherLastName(fixed.motherLastName().strip())
            .motherPrimaryPhone(fixed.motherPrimaryPhoneNumber())
            .motherSecondaryPhone(fixed.motherSecondaryPhoneNumber())
            .address(address)
            .aadhaarNumber(aadhaarNumber)
            .panNumber(panNumber)
            .status(Status.UNAPPROVED)
            .submittedByType(SubmittedByType.STAFF)
            .counselledBy(counselledBy)
            .submittedAt(submittedAt)
            .unapprovedBy(staff)
            .unapprovedAt(submittedAt)
            .build();

    AdmissionApplication savedApplication = saveApplicationOrThrowDuplicate(application);

    List<ApplicationAnswer> answers =
        buildApplicationAnswers(savedApplication, institution, request.answers().custom());
    applicationAnswerRepository.saveAll(answers);

    return toApplicationActionResponse(savedApplication);
  }

  private List<ApplicationAnswer> buildApplicationAnswers(
      AdmissionApplication application,
      Institution institution,
      Map<String, Object> submittedValues) {
    List<ApplicationForm> activeFields =
        applicationFormRepository.findActiveFieldsByInstitution(
            institution, FieldGroup.Status.ACTIVE, ApplicationForm.Status.ACTIVE);
    Map<String, ApplicationForm> fieldsByKey = new HashMap<>();
    for (ApplicationForm field : activeFields) {
      fieldsByKey.put(field.getKey(), field);
    }

    Map<String, Object> values = submittedValues == null ? Map.of() : submittedValues;
    for (String key : values.keySet()) {
      if (!fieldsByKey.containsKey(key)) {
        throw new BadRequestException("Field is unknown or unavailable: " + key);
      }
    }

    List<ApplicationAnswer> answers = new ArrayList<>();
    for (ApplicationForm field : activeFields) {
      Object value = values.get(field.getKey());
      boolean missing =
          value == null
              || value instanceof String text && text.isBlank()
              || value instanceof List<?> list && list.isEmpty();
      if (missing) {
        if (field.isRequired()) {
          throw new BadRequestException("Required field is missing: " + field.getKey());
        }
        continue;
      }

      ApplicationAnswer answer =
          ApplicationAnswer.builder()
              .applicationId(application)
              .fieldId(field)
              .fieldTypeSnapshot(field.getFieldType().name())
              .build();
      switch (field.getFieldType()) {
        case DIGIT, DOUBLE -> {
          if (!(value instanceof Number number)) {
            throw new BadRequestException("Field must be numeric: " + field.getKey());
          }
          BigDecimal numericValue = new BigDecimal(number.toString());
          if (field.getFieldType() == ApplicationForm.FieldType.DIGIT
              && numericValue.stripTrailingZeros().scale() > 0) {
            throw new BadRequestException("Field must be a whole number: " + field.getKey());
          }
          answer.setAnswerNumber(numericValue);
        }
        case ALPHABETS, SINGLE_SELECT -> {
          if (!(value instanceof String text) || text.isBlank()) {
            throw new BadRequestException("Field must contain text value: " + field.getKey());
          }
          String textValue = text.strip();
          if (field.getFieldType() == ApplicationForm.FieldType.SINGLE_SELECT
              && !field.getOptions().contains(textValue)) {
            throw new BadRequestException(
                "Field selection is not an available option: " + field.getKey());
          }
          answer.setAnswerText(textValue);
        }
        case MULTI_SELECT -> {
          List<?> submittedOptions;
          if (value instanceof String text) {
            submittedOptions = List.of(text);
          } else if (value instanceof List<?> options) {
            submittedOptions = options;
          } else {
            throw new BadRequestException(
                "Field must contain one or more options: " + field.getKey());
          }
          List<String> selectedValues = new ArrayList<>();
          for (Object selected : submittedOptions) {
            if (!(selected instanceof String text) || !field.getOptions().contains(text.strip())) {
              throw new BadRequestException(
                  "Field contains an unavailable option: " + field.getKey());
            }
            selectedValues.add(text.strip());
          }
          if (new HashSet<>(selectedValues).size() != selectedValues.size()) {
            throw new BadRequestException("Field options must be unique: " + field.getKey());
          }
          answer.setAnswerValues(selectedValues);
        }
      }
      answers.add(answer);
    }
    return answers;
  }

  private AdmissionApplicationFormLink findActiveFormLinkOrThrow(
      String institutionIdentifier,
      String programIdentifier,
      String academicYearIdentifier,
      String rawToken,
      boolean lock) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    Program program = programService.findOrThrow(institutionIdentifier, programIdentifier);
    AcademicYear academicYear =
        academicYearService.findOrThrow(institution, academicYearIdentifier);
    AdmissionApplicationFormLink formLink = findActiveFormLinkOrThrow(rawToken, lock);
    if (!formLink.getInstitution().getId().equals(institution.getId())
        || !formLink.getProgram().getId().equals(program.getId())
        || !formLink.getAcademicYear().getId().equals(academicYear.getId())) {
      throw new ResourceNotFoundException("Application form link not found");
    }
    return formLink;
  }

  private AdmissionApplicationFormLink findActiveFormLinkOrThrow(String rawToken, boolean lock) {
    String tokenHash = hashApplicationFormToken(rawToken.strip());
    AdmissionApplicationFormLink formLink =
        (lock
                ? admissionApplicationFormLinkRepository.findByTokenHashForUpdate(tokenHash)
                : admissionApplicationFormLinkRepository.findByTokenHash(tokenHash))
            .orElseThrow(() -> new ResourceNotFoundException("Application form link not found"));
    if (!formLink.getExpiresAt().isAfter(Instant.now()) || formLink.getConsumedAt() != null) {
      throw new ResponseStatusException(HttpStatus.GONE, "Application form link expired or used");
    }
    return formLink;
  }

  private static boolean sameLinkSelection(
      AdmissionApplicationFormLink formLink,
      Institution institution,
      Program program,
      AcademicYear academicYear,
      AdmissionEntryType entryType,
      AdmissionCategory admissionCategory,
      AdmissionCasteCategory casteCategory) {
    return formLink.getInstitution().getId().equals(institution.getId())
        && formLink.getProgram().getId().equals(program.getId())
        && formLink.getAcademicYear().getId().equals(academicYear.getId())
        && formLink.getEntryType().getId().equals(entryType.getId())
        && formLink.getAdmissionCategory().getId().equals(admissionCategory.getId())
        && formLink.getAdmissionCasteCategory().getId().equals(casteCategory.getId());
  }

  private static ApplicationFormLinkQueuedResponse toFormLinkResponse(
      AdmissionApplicationFormLink formLink, String emailStatus) {
    return new ApplicationFormLinkQueuedResponse(
        formLink.getId(), "FORM_LINK_SENT", emailStatus, formLink.getExpiresAt());
  }

  private AdmissionApplicationActionResponse toApplicationActionResponse(
      AdmissionApplication application) {
    AdmissionCasteCategory casteCategory = application.getAdmissionCasteCategory();
    return new AdmissionApplicationActionResponse(
        application.getId(),
        application.getApplicationNumber().toUpperCase(Locale.ROOT),
        application.getStatus().name(),
        application.getSubmittedByType() == null ? null : application.getSubmittedByType().name(),
        application.getSubmittedAt(),
        application.getReviewedAt(),
        application.getProgram().getAlias(),
        application.getAdmissionCategory().getName(),
        casteCategory == null ? null : casteCategory.getName(),
        null,
        application.isHostelRequired(),
        application.isTransportationRequired());
  }

  private AdmissionApplication saveApplicationOrThrowDuplicate(AdmissionApplication application) {
    try {
      return admissionApplicationRepository.saveAndFlush(application);
    } catch (DataIntegrityViolationException exception) {
      if (exception.getCause() instanceof ConstraintViolationException violation
          && ("uk_admission_application_number".equals(violation.getConstraintName())
              || "uk_admission_application_institution_year_email"
                  .equals(violation.getConstraintName()))) {
        throw new ConflictException("An application already exists for this email or number");
      }
      throw exception;
    }
  }

  private String generateApplicationNumber(
      Institution institution, Program program, AcademicYear academicYear) {
    String institutionPrefix = institution.getSlug().toLowerCase(Locale.ROOT);
    String programAlias = program.getAlias().toLowerCase(Locale.ROOT);
    int serial =
        admissionApplicationRepository.findMaxSerialForInstitutionAndProgram(
                institution.getId(), program.getId(), institutionPrefix, programAlias)
            + 1;
    return institutionPrefix
        + String.format(Locale.ROOT, "%02d", Math.floorMod(academicYear.getAcademicYear(), 100))
        + programAlias
        + String.format(Locale.ROOT, "%03d", serial);
  }

  private static String generateApplicationFormToken() {
    byte[] bytes = new byte[TOKEN_BYTES];
    SECURE_RANDOM.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  private static String hashApplicationFormToken(String rawToken) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      return HexFormat.of().formatHex(digest.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("SHA-256 is not available", exception);
    }
  }

  private void updateApplicationAnswers(
      AdmissionApplication application,
      Institution institution,
      Map<String, Object> submittedValues) {
    List<ApplicationForm> activeFields =
        applicationFormRepository.findActiveFieldsByInstitution(
            institution, FieldGroup.Status.ACTIVE, ApplicationForm.Status.ACTIVE);
    Map<String, ApplicationForm> activeFieldsByKey = new HashMap<>();
    HashSet<String> activeFieldIds = new HashSet<>();
    for (ApplicationForm field : activeFields) {
      activeFieldsByKey.put(field.getKey(), field);
      activeFieldIds.add(field.getId());
    }
    for (String key : submittedValues.keySet()) {
      if (!activeFieldsByKey.containsKey(key)) {
        throw new BadRequestException("Field is unknown or unavailable: " + key);
      }
    }

    List<ApplicationAnswer> existingAnswers =
        applicationAnswerRepository.findByApplicationId(application);
    Map<String, Object> mergedValues = new HashMap<>();
    List<ApplicationAnswer> activeAnswersToReplace = new ArrayList<>();
    for (ApplicationAnswer answer : existingAnswers) {
      ApplicationForm field = answer.getFieldId();
      if (!activeFieldIds.contains(field.getId())) {
        continue;
      }
      activeAnswersToReplace.add(answer);
      if (answer.getAnswerText() != null) {
        mergedValues.put(field.getKey(), answer.getAnswerText());
      } else if (answer.getAnswerNumber() != null) {
        mergedValues.put(field.getKey(), answer.getAnswerNumber());
      } else if (answer.getAnswerValues() != null) {
        mergedValues.put(field.getKey(), answer.getAnswerValues());
      }
    }
    mergedValues.putAll(submittedValues);

    List<ApplicationAnswer> updatedAnswers =
        buildApplicationAnswers(application, institution, mergedValues);
    applicationAnswerRepository.deleteAllInBatch(activeAnswersToReplace);
    applicationAnswerRepository.saveAll(updatedAnswers);
  }

  private AdmissionCasteCategory findActiveCasteCategoryOrThrow(String identifier) {
    AdmissionCasteCategory casteCategory =
        admissionCasteCategoryRepository.findById(identifier).orElse(null);
    if (casteCategory != null
        && casteCategory.getStatus() == AdmissionCasteCategory.Status.ACTIVE) {
      return casteCategory;
    }

    List<AdmissionCasteCategory> casteMatches =
        admissionCasteCategoryRepository.findByCategoryOrName(
            identifier, AdmissionCasteCategory.Status.ACTIVE, PageRequest.of(0, 2));
    if (casteMatches.isEmpty()) {
      throw new ResourceNotFoundException("Caste category not found");
    }
    if (casteMatches.size() > 1) {
      throw new BadRequestException("Caste category identifier is ambiguous");
    }
    return casteMatches.getFirst();
  }

  private static @Nullable String blankToNull(@Nullable String value) {
    if (value == null) {
      return null;
    }
    String strippedValue = value.strip();
    return strippedValue.isEmpty() ? null : strippedValue;
  }

  private static boolean hasText(@Nullable String value) {
    return value != null && !value.isBlank();
  }

  private AdmissionApplication findApplicationOrThrow(
      Institution institution,
      Program program,
      AcademicYear academicYear,
      String applicationIdentifier) {
    return admissionApplicationRepository
        .findByScopeAndIdOrApplicationNumber(
            institution,
            program,
            academicYear,
            applicationIdentifier.strip().toLowerCase(Locale.ROOT))
        .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
  }

  private AdmissionApplication findApplicationOrThrow(
      Institution institution, AcademicYear academicYear, String applicationIdentifier) {
    return admissionApplicationRepository
        .findByInstitutionAndAcademicYearAndIdOrApplicationNumber(
            institution, academicYear, applicationIdentifier.strip().toLowerCase(Locale.ROOT))
        .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
  }
}
