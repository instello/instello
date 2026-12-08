package in.instello.module.student;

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
import in.instello.module.studentBatch.StudentBatch;
import in.instello.module.studentBatch.StudentBatchService;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import org.hibernate.exception.ConstraintViolationException;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {

  private final ProgramService programService;
  private final ProgramClassService programClassService;
  private final ProgramClassRepository programClassRepository;
  private final StudentRepository studentRepository;
  private final InstitutionRepository institutionRepository;
  private final StudentBatchService studentBatchService;

  public StudentService(
      ProgramService programService,
      ProgramClassService programClassService,
      ProgramClassRepository programClassRepository,
      StudentRepository studentRepository,
      InstitutionRepository institutionRepository,
      StudentBatchService studentBatchService) {
    this.programService = programService;
    this.programClassService = programClassService;
    this.programClassRepository = programClassRepository;
    this.studentRepository = studentRepository;
    this.institutionRepository = institutionRepository;
    this.studentBatchService = studentBatchService;
  }

  @Transactional(readOnly = true)
  public CheckUsnResponse checkUsn(String institutionIdOrSlug, CheckUsnRequest checkUsnRequest) {
    Institution institution = findInstitution(institutionIdOrSlug);

    String usn = checkUsnRequest.usn().toLowerCase(Locale.ROOT);

    return new CheckUsnResponse(
        !studentRepository.existsByUsnIgnoreCaseAndInstitution(usn, institution));
  }

  @Transactional
  public CreateStudentResponse create(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      CreateStudentRequest createStudentRequest) {

    Institution institution = findInstitution(institutionIdOrSlug);

    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    ProgramClass programClass =
        programClassService.findOrThrow(institution, program, programClassIdOrAlias);

    lockClassRoster(programClass);
    String usn = createStudentRequest.usn().toLowerCase(Locale.ROOT);

    Student student =
        Student.builder()
            .institution(institution)
            .program(program)
            .programClass(programClass)
            .usn(usn)
            .firstName(createStudentRequest.firstName())
            .lastName(createStudentRequest.lastName())
            .email(createStudentRequest.email())
            .address(createStudentRequest.address().toAddress())
            .fatherName(createStudentRequest.fatherName())
            .fatherPrimaryPhoneNumber(createStudentRequest.fatherPrimaryPhoneNumber())
            .fatherSecondaryPhoneNumber(createStudentRequest.fatherSecondaryPhoneNumber())
            .motherName(createStudentRequest.motherName())
            .motherPrimaryPhoneNumber(createStudentRequest.motherPrimaryPhoneNumber())
            .motherSecondaryPhoneNumber(createStudentRequest.motherSecondaryPhoneNumber())
            .primaryPhoneNumber(createStudentRequest.primaryPhoneNumber())
            .secondaryPhoneNumber(createStudentRequest.secondaryPhoneNumber())
            .build();

    Student saved = save(student);
    return new CreateStudentResponse(
        saved.getId(), saved.getUsn(), saved.getFirstName(), saved.getLastName(), saved.isActive());
  }

  @Transactional(readOnly = true)
  public PageResponse<StudentResponse> list(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      boolean active,
      @Nullable String search,
      @Nullable String batchIdOrLabel,
      @Nullable Boolean batchAssigned,
      Pageable pageable) {
    ProgramClass programClass =
        findProgramClass(institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias);
    StudentBatch batch =
        batchIdOrLabel == null || batchIdOrLabel.isBlank()
            ? null
            : studentBatchService.findBatchForStudentFilter(programClass, batchIdOrLabel);

    Institution institution = programClass.getInstitution();
    Program program = programClass.getProgram();
    Specification<Student> specification =
        (root, query, cb) ->
            cb.and(
                cb.equal(root.get("institution"), institution),
                cb.equal(root.get("program"), program),
                cb.equal(root.get("programClass"), programClass),
                cb.equal(root.get("active"), active));

    if (batch != null) {
      specification = specification.and((root, query, cb) -> cb.equal(root.get("batch"), batch));
    } else if (batchAssigned != null) {
      boolean assigned = batchAssigned;
      specification =
          specification.and(
              (root, query, cb) ->
                  assigned ? cb.isNotNull(root.get("batch")) : cb.isNull(root.get("batch")));
    }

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

    return PageResponse.from(
        studentRepository.findAll(specification, pageable).map(StudentResponse::from));
  }

  @Transactional(readOnly = true)
  public StudentResponse show(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String studentIdOrUsn) {
    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    ProgramClass programClass =
        programClassService.findOrThrow(institution, program, programClassIdOrAlias);
    return StudentResponse.from(findOrThrow(studentIdOrUsn, institution, program, programClass));
  }

  private ProgramClass findProgramClass(
      String institutionIdOrSlug, String programIdOrAlias, String programClassIdOrAlias) {
    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    return programClassService.findOrThrow(institution, program, programClassIdOrAlias);
  }

  @Transactional
  public MoveStudentResponse moveStudent(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String sourceClassIdOrAlias,
      MoveStudentRequest moveStudentRequest) {
    String targetClassReference = moveStudentRequest.targetClassIdOrAlias();
    String targetBatchReference = moveStudentRequest.targetBatchIdOrnumIdx();
    if (targetClassReference == null && targetBatchReference == null) {
      throw new BadRequestException("Provide a destination class or batch");
    }
    if (targetClassReference != null && targetClassReference.isBlank()) {
      throw new BadRequestException("Destination class must not be blank");
    }

    ProgramClass sourceClass =
        findProgramClass(institutionIdOrSlug, programIdOrAlias, sourceClassIdOrAlias);
    ProgramClass targetClass =
        targetClassReference == null
            ? sourceClass
            : programClassService.findOrThrow(
                sourceClass.getInstitution(),
                sourceClass.getProgram(),
                targetClassReference.strip());
    Stream.of(sourceClass.getId(), targetClass.getId())
        .distinct()
        .sorted()
        .forEach(studentBatchService::lockProgramClass);

    StudentBatch targetBatch =
        targetBatchReference == null
            ? null
            : studentBatchService.findActiveDestinationBatch(targetClass, targetBatchReference);
    Set<Student> students =
        studentBatchService.findSelectedStudents(
            sourceClass, moveStudentRequest.studentIdsOrUsns());
    String destinationBatchId =
        targetBatch == null ? null : Objects.requireNonNull(targetBatch.getId());
    String destinationBatchName =
        targetBatch == null ? null : "Batch-" + targetBatch.getDisplayName();
    List<MoveStudentResponse.StudentDetails> movedStudents = new ArrayList<>(students.size());
    var sourceBatches = new LinkedHashMap<@Nullable String, MoveStudentResponse.SourceBatch>();
    for (Student student : students) {
      StudentBatch sourceBatch = student.getBatch();
      String sourceBatchId =
          sourceBatch == null ? null : Objects.requireNonNull(sourceBatch.getId());
      sourceBatches
          .computeIfAbsent(
              sourceBatchId,
              id ->
                  new MoveStudentResponse.SourceBatch(
                      id,
                      sourceBatch == null ? null : "Batch-" + sourceBatch.getDisplayName(),
                      new ArrayList<>()))
          .studentIds()
          .add(student.getId());
      movedStudents.add(
          new MoveStudentResponse.StudentDetails(
              student.getId(), student.getUsn(), student.getFirstName(), student.getLastName()));
      student.setProgramClass(targetClass);
      student.setBatch(targetBatch);
    }
    studentRepository.flush();
    var sharedSource = sourceBatches.size() == 1 ? sourceBatches.values().iterator().next() : null;
    return new MoveStudentResponse(
        movedStudents,
        sharedSource == null ? null : sharedSource.id(),
        sharedSource == null ? null : sharedSource.name(),
        destinationBatchId,
        destinationBatchName,
        sourceClass.getId(),
        sourceClass.getName(),
        targetClass.getId(),
        targetClass.getName(),
        sourceBatches.size() > 1 ? List.copyOf(sourceBatches.values()) : List.of());
  }

  @Transactional
  public StudentResponse update(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String studentIdOrUsn,
      UpdateStudentRequest request) {
    Student student =
        findForUpdateOrThrow(
            institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias, studentIdOrUsn);

    request.applyTo(student);

    return StudentResponse.from(save(student));
  }

  @Transactional
  public StudentResponse updatePhone(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String studentIdOrUsn,
      String field,
      @Nullable String phoneNumber) {
    Student student =
        findForUpdateOrThrow(
            institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias, studentIdOrUsn);

    switch (field) {
      case "primaryPhoneNumber" -> {
        if (phoneNumber == null) {
          throw new BadRequestException("Student primary phone number is required");
        }
        setPrimaryPhone(student, phoneNumber);
      }
      case "secondaryPhoneNumber" -> student.setSecondaryPhoneNumber(phoneNumber);
      case "fatherPrimaryPhoneNumber" -> student.setFatherPrimaryPhoneNumber(phoneNumber);
      case "fatherSecondaryPhoneNumber" -> student.setFatherSecondaryPhoneNumber(phoneNumber);
      case "motherPrimaryPhoneNumber" -> student.setMotherPrimaryPhoneNumber(phoneNumber);
      case "motherSecondaryPhoneNumber" -> student.setMotherSecondaryPhoneNumber(phoneNumber);
      default -> throw new BadRequestException("Unknown student phone field");
    }
    return StudentResponse.from(save(student));
  }

  @Transactional
  public StudentActivationResponse activate(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String studentIdOrUsn) {

    Student student =
        findForUpdateOrThrow(
            institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias, studentIdOrUsn, true);

    if (student.isActive()) {
      throw new BadRequestException("Student is active already");
    }

    student.setActive(true);
    return StudentActivationResponse.from(save(student));
  }

  @Transactional
  public StudentActivationResponse deactivate(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String studentIdOrUsn) {

    Student student =
        findForUpdateOrThrow(
            institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias, studentIdOrUsn, true);

    if (!student.isActive()) {
      throw new BadRequestException("Student is not active");
    }

    student.setActive(false);
    return StudentActivationResponse.from(save(student));
  }

  @Transactional
  public UpdateUsnResponse updateUsn(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String studentIdOrUsn,
      UpdateUsnRequest request) {
    Student student =
        findForUpdateOrThrow(
            institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias, studentIdOrUsn);

    String usn = request.usn().toLowerCase(Locale.ROOT);
    if (usn.equals(student.getUsn())) {
      return new UpdateUsnResponse(student.getId(), student.getUsn());
    }

    student.setUsn(usn);
    Student saved = save(student);
    return new UpdateUsnResponse(saved.getId(), saved.getUsn());
  }

  private void setPrimaryPhone(Student student, String phoneNumber) {
    if (!phoneNumber.equals(student.getPrimaryPhoneNumber())
        && studentRepository.existsByInstitutionAndPrimaryPhoneNumberAndIdNot(
            student.getInstitution(), phoneNumber, student.getId())) {
      throw new ConflictException("Primary phone number already exists in this institution");
    }
    student.setPrimaryPhoneNumber(phoneNumber);
  }

  private Student save(Student student) {
    try {
      return studentRepository.saveAndFlush(student);
    } catch (DataIntegrityViolationException exception) {
      if (exception.getCause() instanceof ConstraintViolationException violation) {
        String constraint = violation.getConstraintName();
        if (Student.UK_USN.equals(constraint)) {
          throw new ConflictException("USN already exists in this institution");
        }
        if (Student.UK_EMAIL.equals(constraint)) {
          throw new ConflictException("Email already exists in this institution");
        }
        if (Student.UK_PRIMARY_PHONE.equals(constraint)) {
          throw new ConflictException("Primary phone number already exists in this institution");
        }
        if (Student.CK_PARENT_PRIMARY_PHONE.equals(constraint)) {
          throw new BadRequestException("Provide the primary phone number of at least one parent");
        }
      }
      throw exception;
    }
  }

  private Institution findInstitution(String institution) {
    return institutionRepository
        .findByIdentifier(institution)
        .orElseThrow(() -> new ResourceNotFoundException("Institution Id not found"));
  }

  private void lockClassRoster(ProgramClass programClass) {
    programClassRepository
        .findForBatchUpdate(programClass.getId())
        .orElseThrow(() -> new ResourceNotFoundException("Class not found"));
  }

  public Student findOrThrow(
      String studentIdOrUsn, Institution institution, Program program, ProgramClass programClass) {
    return studentRepository
        .findByIdentifier(institution, program, programClass, studentIdOrUsn)
        .orElseThrow(() -> new ResourceNotFoundException("Student record not found in class"));
  }

  private Student findForUpdateOrThrow(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String studentIdOrUsn) {
    return findForUpdateOrThrow(
        institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias, studentIdOrUsn, false);
  }

  private Student findForUpdateOrThrow(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      String studentIdOrUsn,
      boolean lockRoster) {
    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    ProgramClass programClass =
        programClassService.findOrThrow(institution, program, programClassIdOrAlias);
    if (lockRoster) {
      lockClassRoster(programClass);
    }

    return studentRepository
        .findByIdentifierForUpdate(institution, program, programClass, studentIdOrUsn)
        .orElseThrow(() -> new ResourceNotFoundException("Student record not found in class"));
  }
}
