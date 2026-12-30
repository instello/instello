package in.instello.module.admission;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.academicPattern.entity.AcademicStage;
import in.instello.module.academicYear.AcademicYear;
import in.instello.module.academicYear.AcademicYearService;
import in.instello.module.admission.dto.AdmissionApplication.CheckApplicantEmailRequest;
import in.instello.module.admission.dto.AdmissionApplication.SubmitApplicantApplicationRequest;
import in.instello.module.admission.entity.AdmissionApplication;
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
import in.instello.module.admission.service.AdmissionApplicationService;
import in.instello.module.admission.service.AdmissionCategoryService;
import in.instello.module.admission.service.AdmissionEntryTypeService;
import in.instello.module.institution.InstitutionService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.program.Program;
import in.instello.module.program.ProgramRepository;
import in.instello.module.program.ProgramService;
import in.instello.module.user.repository.UserRepository;
import in.instello.notification.email.EmailTemplateService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AdmissionApplicationServiceTest {

  private static final String TOKEN = "test-application-form-token";

  @Mock private InstitutionService institutionService;
  @Mock private AcademicYearService academicYearService;
  @Mock private ProgramService programService;
  @Mock private ProgramRepository programRepository;
  @Mock private AdmissionApplicationRepository applicationRepository;
  @Mock private AdmissionApplicationFormLinkRepository formLinkRepository;
  @Mock private ApplicationAnswerRepository answerRepository;
  @Mock private ApplicationFormRepository applicationFormRepository;
  @Mock private AdmissionEntryTypeService entryTypeService;
  @Mock private AdmissionCategoryService categoryService;
  @Mock private AdmissionCasteCategoryRepository casteCategoryRepository;
  @Mock private IntakeRepository intakeRepository;
  @Mock private UserRepository userRepository;
  @Mock private EmailTemplateService emailTemplateService;

  private AdmissionApplicationService service;
  private Institution institution;
  private Program program;
  private AcademicYear academicYear;
  private AdmissionCategory category;
  private AdmissionCasteCategory casteCategory;
  private AdmissionEntryType entryType;
  private AdmissionApplicationFormLink formLink;

  @BeforeEach
  void setUp() {
    service =
        new AdmissionApplicationService(
            institutionService,
            academicYearService,
            programService,
            programRepository,
            applicationRepository,
            formLinkRepository,
            answerRepository,
            applicationFormRepository,
            entryTypeService,
            categoryService,
            casteCategoryRepository,
            intakeRepository,
            userRepository,
            "https://example.test/apply",
            emailTemplateService);

    institution = Institution.builder().id("institution-id").name("KSDC").slug("ksdc").build();
    program = Program.builder().id("program-id").name("Computer Science").alias("cse").build();
    academicYear =
        AcademicYear.builder()
            .id("academic-year-id")
            .academicYear(2026)
            .label("2026-27")
            .status(AcademicYear.Status.ACTIVE)
            .build();
    category = AdmissionCategory.builder().id("category-id").name("Management").build();
    casteCategory =
        AdmissionCasteCategory.builder().id("caste-id").name("General").category("GENERAL").build();
    entryType =
        AdmissionEntryType.builder()
            .id("entry-type-id")
            .name("Regular")
            .academicStage(mock(AcademicStage.class))
            .build();
    formLink =
        AdmissionApplicationFormLink.builder()
            .institution(institution)
            .program(program)
            .academicYear(academicYear)
            .entryType(entryType)
            .admissionCategory(category)
            .admissionCasteCategory(casteCategory)
            .email("applicant@example.edu")
            .build();
  }

  @Test
  void checkApplicantEmailReturnsAvailableWhenNoMatchingApplicationExists() {
    when(institutionService.findOrThrow("ksdc")).thenReturn(institution);
    when(academicYearService.findOrThrow(institution, "2026-27")).thenReturn(academicYear);
    when(applicationRepository.findByInstitutionAndAcademicYearAndEmailIgnoreCase(
            institution, academicYear, "applicant@example.edu"))
        .thenReturn(Optional.empty());

    var response =
        service.checkApplicantEmailForAcademicYear(
            "ksdc", "2026-27", new CheckApplicantEmailRequest(" Applicant@Example.edu "));

    assertThat(response.available()).isTrue();
    assertThat(response.applicationNumber()).isNull();
    verify(applicationRepository)
        .findByInstitutionAndAcademicYearAndEmailIgnoreCase(
            institution, academicYear, "applicant@example.edu");
  }

  @Test
  void checkApplicantEmailReturnsExistingApplicationSummary() {
    when(institutionService.findOrThrow("ksdc")).thenReturn(institution);
    when(academicYearService.findOrThrow(institution, "2026-27")).thenReturn(academicYear);
    AdmissionApplication existing =
        AdmissionApplication.builder()
            .applicationNumber("ksdc26cse007")
            .institution(institution)
            .program(program)
            .build();
    when(applicationRepository.findByInstitutionAndAcademicYearAndEmailIgnoreCase(
            institution, academicYear, "applicant@example.edu"))
        .thenReturn(Optional.of(existing));

    var response =
        service.checkApplicantEmailForAcademicYear(
            "ksdc", "2026-27", new CheckApplicantEmailRequest("applicant@example.edu"));

    assertThat(response.available()).isFalse();
    assertThat(response.applicationNumber()).isEqualTo("KSDC26CSE007");
    assertThat(response.institutionName()).isEqualTo("KSDC");
    assertThat(response.programName()).isEqualTo("Computer Science");
  }

  @Test
  void applicantSubmissionRejectsUnknownToken() {
    when(formLinkRepository.findByTokenHashForUpdate(tokenHash(TOKEN)))
        .thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.submitApplicantApplication(TOKEN, validRequest(Map.of())))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void applicantSubmissionRejectsExpiredAndAlreadyConsumedLinks() {
    when(formLinkRepository.findByTokenHashForUpdate(tokenHash(TOKEN)))
        .thenReturn(Optional.of(formLink));
    formLink.setExpiresAt(Instant.now().minusSeconds(1));
    assertGone();

    formLink.setExpiresAt(Instant.now().plusSeconds(60));
    formLink.setConsumedAt(Instant.now().minusSeconds(1));
    assertGone();
  }

  @Test
  void applicantSubmissionRejectsDuplicateEmailBeforeSaving() {
    givenValidUnconsumedLink();
    when(applicationRepository.findByInstitutionAndAcademicYearAndEmailIgnoreCase(
            institution, academicYear, "applicant@example.edu"))
        .thenReturn(Optional.of(AdmissionApplication.builder().build()));

    assertThatThrownBy(() -> service.submitApplicantApplication(TOKEN, validRequest(Map.of())))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("already exists");
    verify(applicationRepository, never()).saveAndFlush(any());
    verify(intakeRepository, never())
        .existsByProgramAndAcademicYearAndAdmissionCategory(program, academicYear, category);
  }

  @Test
  void applicantSubmissionRejectsArchivedProgram() {
    givenValidUnconsumedLink();
    program.setArchive(true);

    assertThatThrownBy(() -> service.submitApplicantApplication(TOKEN, validRequest(Map.of())))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("Archived programs");
    verify(applicationRepository, never()).saveAndFlush(any());
  }

  @Test
  void applicantSubmissionRejectsCompletedAcademicYear() {
    givenValidUnconsumedLink();
    academicYear.setStatus(AcademicYear.Status.COMPLETED);
    when(applicationRepository.findByInstitutionAndAcademicYearAndEmailIgnoreCase(
            institution, academicYear, "applicant@example.edu"))
        .thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.submitApplicantApplication(TOKEN, validRequest(Map.of())))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("completed academic year");
    verify(intakeRepository, never())
        .existsByProgramAndAcademicYearAndAdmissionCategory(program, academicYear, category);
  }

  @Test
  void applicantSubmissionRejectsWhenSelectedCategoryHasNoActiveIntake() {
    givenValidUnconsumedLink();
    when(applicationRepository.findByInstitutionAndAcademicYearAndEmailIgnoreCase(
            institution, academicYear, "applicant@example.edu"))
        .thenReturn(Optional.empty());
    when(intakeRepository.existsByProgramAndAcademicYearAndAdmissionCategory(
            program, academicYear, category))
        .thenReturn(false);

    assertThatThrownBy(() -> service.submitApplicantApplication(TOKEN, validRequest(Map.of())))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("no intake");
    verify(applicationRepository, never()).saveAndFlush(any());
  }

  @Test
  void applicantSubmissionRequiresRequiredCustomAnswers() {
    givenSubmissionPassesEligibility();
    ApplicationForm requiredField =
        ApplicationForm.builder()
            .id("school-field-id")
            .key("school-name")
            .fieldType(ApplicationForm.FieldType.ALPHABETS)
            .required(true)
            .build();
    when(applicationFormRepository.findActiveFieldsByInstitution(
            eq(institution), eq(FieldGroup.Status.ACTIVE), eq(ApplicationForm.Status.ACTIVE)))
        .thenReturn(List.of(requiredField));

    assertThatThrownBy(() -> service.submitApplicantApplication(TOKEN, validRequest(Map.of())))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("Required field is missing");
    verify(answerRepository, never()).saveAll(anyList());
  }

  @Test
  void applicantSubmissionPersistsMultiSelectAnswerAsArray() {
    givenSubmissionPassesEligibility();
    ApplicationForm interestsField =
        ApplicationForm.builder()
            .id("interests-field-id")
            .key("interests")
            .fieldType(ApplicationForm.FieldType.MULTI_SELECT)
            .options(List.of("music", "coding", "sports"))
            .required(false)
            .build();
    when(applicationFormRepository.findActiveFieldsByInstitution(
            eq(institution), eq(FieldGroup.Status.ACTIVE), eq(ApplicationForm.Status.ACTIVE)))
        .thenReturn(List.of(interestsField));
    when(applicationRepository.findMaxSerialForInstitutionAndProgram(
            "institution-id", "program-id", "ksdc", "cse"))
        .thenReturn(0);
    when(applicationRepository.saveAndFlush(any(AdmissionApplication.class)))
        .thenAnswer(
            invocation -> {
              AdmissionApplication application = invocation.getArgument(0);
              application.setId("application-id");
              return application;
            });

    var response =
        service.submitApplicantApplication(
            TOKEN, validRequest(Map.of("interests", List.of("music", "coding"))));

    assertThat(response.applicationNumber()).isEqualTo("KSDC26CSE001");
    @SuppressWarnings("unchecked")
    ArgumentCaptor<Iterable<ApplicationAnswer>> savedAnswers =
        ArgumentCaptor.forClass(Iterable.class);
    verify(answerRepository).saveAll(savedAnswers.capture());
    assertThat(savedAnswers.getValue())
        .singleElement()
        .satisfies(
            answer -> {
              assertThat(answer.getAnswerValues()).containsExactly("music", "coding");
              assertThat(answer.getAnswerText()).isNull();
              assertThat(answer.getAnswerNumber()).isNull();
            });
    verify(formLinkRepository).save(formLink);
  }

  @Test
  void applicantSubmissionRejectsCustomOptionOutsideConfiguredOptions() {
    givenSubmissionPassesEligibility();
    ApplicationForm interestsField =
        ApplicationForm.builder()
            .id("interests-field-id")
            .key("interests")
            .fieldType(ApplicationForm.FieldType.MULTI_SELECT)
            .options(List.of("music", "coding"))
            .required(false)
            .build();
    when(applicationFormRepository.findActiveFieldsByInstitution(
            eq(institution), eq(FieldGroup.Status.ACTIVE), eq(ApplicationForm.Status.ACTIVE)))
        .thenReturn(List.of(interestsField));
    when(applicationRepository.findMaxSerialForInstitutionAndProgram(
            "institution-id", "program-id", "ksdc", "cse"))
        .thenReturn(0);
    when(applicationRepository.saveAndFlush(any(AdmissionApplication.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    assertThatThrownBy(
            () ->
                service.submitApplicantApplication(
                    TOKEN, validRequest(Map.of("interests", List.of("music", "gaming")))))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("unavailable option");
    verify(answerRepository, never()).saveAll(anyList());
  }

  private void givenValidUnconsumedLink() {
    when(formLinkRepository.findByTokenHashForUpdate(tokenHash(TOKEN)))
        .thenReturn(Optional.of(formLink));
    formLink.setExpiresAt(Instant.now().plusSeconds(600));
    formLink.setConsumedAt(null);
  }

  private void givenSubmissionPassesEligibility() {
    givenValidUnconsumedLink();
    when(applicationRepository.findByInstitutionAndAcademicYearAndEmailIgnoreCase(
            institution, academicYear, "applicant@example.edu"))
        .thenReturn(Optional.empty());
    when(intakeRepository.existsByProgramAndAcademicYearAndAdmissionCategory(
            program, academicYear, category))
        .thenReturn(true);
  }

  private void assertGone() {
    assertThatThrownBy(() -> service.submitApplicantApplication(TOKEN, validRequest(Map.of())))
        .isInstanceOf(ResponseStatusException.class)
        .extracting(exception -> ((ResponseStatusException) exception).getStatusCode())
        .isEqualTo(HttpStatus.GONE);
  }

  private static SubmitApplicantApplicationRequest validRequest(Map<String, Object> custom) {
    return new SubmitApplicantApplicationRequest(
        new SubmitApplicantApplicationRequest.Answers(
            new SubmitApplicantApplicationRequest.FixedAnswers(
                "Ananya",
                "Rao",
                LocalDate.of(2007, 4, 12),
                "Female",
                "9876543210",
                null,
                new SubmitApplicantApplicationRequest.ApplicantAddress(
                    "12 College Road", null, "Bengaluru", "Karnataka", "560001", "India"),
                "Ravi",
                "Rao",
                "9876501234",
                null,
                "Meera",
                "Rao",
                null,
                null,
                null,
                null,
                false,
                false),
            custom));
  }

  private static String tokenHash(String token) {
    try {
      return HexFormat.of()
          .formatHex(
              MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception exception) {
      throw new AssertionError(exception);
    }
  }
}
