package in.instello.module.student;

import in.instello.common.address.Address;
import in.instello.common.address.dto.AddressRequest;
import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.common.responses.PageResponse;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.program.Program;
import in.instello.module.program.ProgramService;
import in.instello.module.programClass.ProgramClass;
import in.instello.module.programClass.ProgramClassRepository;
import in.instello.module.programClass.ProgramClassService;
import in.instello.module.student.dto.*;
import java.util.Locale;
import org.hibernate.exception.ConstraintViolationException;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class StudentService {

  private final ProgramService programService;
  private final ProgramClassService programClassService;
  private final ProgramClassRepository programClassRepository;
  private final StudentRepository studentRepository;
  private final InstitutionRepository institutionRepository;

  public StudentService(
      ProgramService programService,
      ProgramClassService programClassService,
      ProgramClassRepository programClassRepository,
      StudentRepository studentRepository,
      InstitutionRepository institutionRepository) {
    this.programService = programService;
    this.programClassService = programClassService;
    this.programClassRepository = programClassRepository;
    this.studentRepository = studentRepository;
    this.institutionRepository = institutionRepository;
  }

  @Transactional(readOnly = true)
  public CheckUsnResponse checkUsn(String institutionIdOrSlug, CheckUsnRequest checkUsnRequest) {
    Institution institution = findInstitution(institutionIdOrSlug);

    String usn = checkUsnRequest.usn().toLowerCase(Locale.ROOT);

    boolean available = !studentRepository.existsByUsnInInstitution(usn, institution);
    return new CheckUsnResponse(available);
  }

  @Transactional
  public CreateStudentResponse create(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      CreateStudentRequest createStudentRequest) {

    requireParentPrimaryPhone(
        createStudentRequest.fatherPrimaryPhoneNumber(),
        createStudentRequest.motherPrimaryPhoneNumber());

    Institution institution = findInstitution(institutionIdOrSlug);

    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    ProgramClass programClass =
        programClassService.findOrThrow(institution, program, programClassIdOrAlias);

    lockClassRoster(programClass);
    String usn = createStudentRequest.usn().toLowerCase(Locale.ROOT);

    if (studentRepository.existsByUsnInInstitution(usn, institution)) {
      throw new ConflictException("USN already exists in this institution");
    }

    AddressRequest address = createStudentRequest.address();
    Student student =
        Student.builder()
            .institution(institution)
            .program(program)
            .programClass(programClass)
            .usn(usn)
            .firstName(createStudentRequest.firstName())
            .lastName(createStudentRequest.lastName())
            .email(createStudentRequest.email())
            .address(
                Address.builder()
                    .lineOne(address.lineOne())
                    .lineTwo(address.lineTwo())
                    .city(address.city())
                    .state(address.state())
                    .postalCode(address.postalCode())
                    .build())
            .fatherName(createStudentRequest.fatherName())
            .fatherPrimaryPhoneNumber(createStudentRequest.fatherPrimaryPhoneNumber())
            .fatherSecondaryPhoneNumber(createStudentRequest.fatherSecondaryPhoneNumber())
            .motherName(createStudentRequest.motherName())
            .motherPrimaryPhoneNumber(createStudentRequest.motherPrimaryPhoneNumber())
            .motherSecondaryPhoneNumber(createStudentRequest.motherSecondaryPhoneNumber())
            .primaryPhoneNumber(createStudentRequest.primaryPhoneNumber())
            .secondaryPhoneNumber(createStudentRequest.secondaryPhoneNumber())
            .build();

    try {
      Student saved = studentRepository.saveAndFlush(student);
      return new CreateStudentResponse(
          saved.getId(),
          saved.getUsn(),
          saved.getFirstName(),
          saved.getLastName(),
          saved.isActive());
    } catch (DataIntegrityViolationException exception) {
      throw studentConstraintError(exception);
    }
  }

  @Transactional(readOnly = true)
  public PageResponse<StudentResponse> listByScope(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      boolean active,
      @Nullable String search,
      Pageable pageable) {
    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    ProgramClass programClass =
        programClassService.findOrThrow(institution, program, programClassIdOrAlias);

    Specification<Student> specification =
        (root, query, cb) ->
            cb.and(
                cb.equal(root.get("institution"), institution),
                cb.equal(root.get("program"), program),
                cb.equal(root.get("programClass"), programClass),
                cb.equal(root.get("active"), active));

    if (search != null && !search.isBlank()) {
      String term =
          search
              .strip()
              .toLowerCase(Locale.ROOT)
              .replace("!", "!!")
              .replace("%", "!%")
              .replace("_", "!_");
      String pattern = "%" + term + "%";
      specification =
          specification.and(
              (root, query, cb) -> {
                var firstName = cb.lower(root.get("firstName"));
                var lastName = cb.lower(root.get("lastName"));
                var fullName = cb.concat(cb.concat(firstName, " "), lastName);
                return cb.or(
                    cb.like(cb.lower(root.get("usn")), pattern, '!'),
                    cb.like(firstName, pattern, '!'),
                    cb.like(lastName, pattern, '!'),
                    cb.like(fullName, pattern, '!'),
                    cb.like(cb.lower(root.get("email")), pattern, '!'));
              });
    }

    Sort usnOrder = Sort.by(Sort.Direction.ASC, "usn");
    Pageable orderedPage =
        pageable.isPaged()
            ? PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), usnOrder)
            : Pageable.unpaged(usnOrder);
    return PageResponse.from(
        studentRepository.findAll(specification, orderedPage).map(StudentResponse::from));
  }

  public StudentResponse show(String institutionIdOrSlug, String studentIdorUsn) {
    Student student = findOrThrowInInstitution(institutionIdOrSlug, studentIdorUsn);

    return StudentResponse.from(student);
  }

  @Transactional
  public StudentResponse update(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String studentIdOrUsn,
      UpdateStudentRequest request) {
    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    ProgramClass programClass =
        programClassService.findOrThrow(institution, program, programClassIdOrAlias);

    Student student = findOrThrow(studentIdOrUsn, institution, program, programClass);

    String primaryPhone = request.primaryPhoneNumberOr(student.getPrimaryPhoneNumber());
    if (!primaryPhone.equals(student.getPrimaryPhoneNumber())
        && studentRepository.existsByInstitutionAndPrimaryPhoneNumberAndIdNot(
            institution, primaryPhone, student.getId())) {
      throw new ConflictException("Primary phone number already exists in this institution");
    }

    request.applyTo(student);
    requireParentPrimaryPhone(
        student.getFatherPrimaryPhoneNumber(), student.getMotherPrimaryPhoneNumber());
    try {
      studentRepository.flush();
    } catch (DataIntegrityViolationException exception) {
      throw studentConstraintError(exception);
    }
    return StudentResponse.from(student);
  }

  @Transactional
  public StudentActivationResponse activate(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String studentIdOrUsn) {

    Institution institution = findInstitution(institutionIdOrSlug);

    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    ProgramClass programClass =
        programClassService.findOrThrow(institution, program, programClassIdOrAlias);

    lockClassRoster(programClass);
    Student student = findOrThrow(studentIdOrUsn, institution, program, programClass);

    if (student.isActive()) {
      throw new BadRequestException("Student is active already");
    }

    student.setActive(true);
    return StudentActivationResponse.from(student);
  }

  @Transactional
  public StudentActivationResponse deactivate(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String studentIdOrUsn) {

    Institution institution = findInstitution(institutionIdOrSlug);

    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    ProgramClass programClass =
        programClassService.findOrThrow(institution, program, programClassIdOrAlias);

    lockClassRoster(programClass);
    Student student = findOrThrow(studentIdOrUsn, institution, program, programClass);

    if (!student.isActive()) {
      throw new BadRequestException("Student is not active");
    }

    student.setActive(false);
    return StudentActivationResponse.from(student);
  }

  @Transactional
  public UpdateUsnResponse updateUsn(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String studentIdOrUsn,
      UpdateUsnRequest request) {
    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    ProgramClass programClass =
        programClassService.findOrThrow(institution, program, programClassIdOrAlias);

    Student student = findOrThrow(studentIdOrUsn, institution, program, programClass);

    String usn = request.usn().toLowerCase(Locale.ROOT);
    if (usn.equals(student.getUsn())) {
      return new UpdateUsnResponse(student.getId(), student.getUsn());
    }

    if (studentRepository.existsByUsnIgnoreCaseAndIdNotAndInstitution(
        usn, student.getId(), institution)) {
      throw new ConflictException("USN already exists in this institution");
    }

    student.setUsn(usn);
    try {
      studentRepository.flush();
    } catch (DataIntegrityViolationException exception) {
      if (exception.getCause() instanceof ConstraintViolationException violation
          && "uk_students_institution_usn".equals(violation.getConstraintName())) {
        throw new ConflictException("USN already exists in this institution");
      }
      throw exception;
    }
    return new UpdateUsnResponse(student.getId(), student.getUsn());
  }

  // private methods

  private static void requireParentPrimaryPhone(
      @Nullable String fatherPrimaryPhone, @Nullable String motherPrimaryPhone) {
    if (!StringUtils.hasText(fatherPrimaryPhone) && !StringUtils.hasText(motherPrimaryPhone)) {
      throw new BadRequestException("Provide the primary phone number of at least one parent");
    }
  }

  private static RuntimeException studentConstraintError(
      DataIntegrityViolationException exception) {
    if (exception.getCause() instanceof ConstraintViolationException violation
        && violation.getConstraintName() != null) {
      return switch (violation.getConstraintName()) {
        case "uk_students_institution_usn" ->
            new ConflictException("USN already exists in this institution");
        case "uk_students_institution_email" ->
            new ConflictException("Email already exists in this institution");
        case "uk_students_institution_primary_phone" ->
            new ConflictException("Primary phone number already exists in this institution");
        case "ck_students_parent_primary_phone" ->
            new BadRequestException("Provide the primary phone number of at least one parent");
        default -> exception;
      };
    }
    return exception;
  }

  private Institution findInstitution(String institution) {
    return institutionRepository
        .findByIdOrSlug(institution, institution)
        .orElseThrow(() -> new ResourceNotFoundException("Institution Id not found"));
  }

  private void lockClassRoster(ProgramClass programClass) {
    programClassRepository
        .findForBatchUpdate(programClass.getId())
        .orElseThrow(() -> new ResourceNotFoundException("Class not found"));
  }

  public Student findOrThrowInInstitution(String institutionIdOrSlug, String studentIdOrUsn) {
    Institution institution = findInstitution(institutionIdOrSlug);

    return studentRepository
        .findByIdOrUsnInInstitution(studentIdOrUsn, studentIdOrUsn, institution)
        .orElseThrow(() -> new ResourceNotFoundException("Student record not found"));
  }

  public Student findOrThrow(
      String studentIdOrUsn, Institution institution, Program program, ProgramClass programClass) {
    return studentRepository
        .findByIdOrUsn(institution, program, programClass, studentIdOrUsn)
        .orElseThrow(() -> new ResourceNotFoundException("Student record not found in class"));
  }
}
