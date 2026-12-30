package in.instello.module.admission.service;

import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.academicYear.AcademicYear;
import in.instello.module.academicYear.AcademicYearRepository;
import in.instello.module.admission.dto.category.AdmissionCategoryResponse;
import in.instello.module.admission.dto.intake.CreateIntakeRequest;
import in.instello.module.admission.dto.intake.IntakeResponse;
import in.instello.module.admission.dto.intake.UpdateIntakeRequest;
import in.instello.module.admission.entity.AdmissionCategory;
import in.instello.module.admission.entity.Intake;
import in.instello.module.admission.repository.AdmissionCategoryRepository;
import in.instello.module.admission.repository.IntakeRepository;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.program.Program;
import in.instello.module.program.ProgramRepository;
import java.math.BigDecimal;
import java.util.List;
import org.hibernate.exception.ConstraintViolationException;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IntakeService {

  private static final String DUPLICATE_INTAKE =
      "An intake already exists for this program, academic year, and admission category";

  private final InstitutionRepository institutionRepository;
  private final ProgramRepository programRepository;
  private final AcademicYearRepository academicYearRepository;
  private final AdmissionCategoryRepository admissionCategoryRepository;
  private final IntakeRepository intakeRepository;

  public IntakeService(
      InstitutionRepository institutionRepository,
      ProgramRepository programRepository,
      AcademicYearRepository academicYearRepository,
      AdmissionCategoryRepository admissionCategoryRepository,
      IntakeRepository intakeRepository) {
    this.institutionRepository = institutionRepository;
    this.programRepository = programRepository;
    this.academicYearRepository = academicYearRepository;
    this.admissionCategoryRepository = admissionCategoryRepository;
    this.intakeRepository = intakeRepository;
  }

  @Transactional(readOnly = true)
  public void requireIntake(
      Program program, AcademicYear academicYear, AdmissionCategory admissionCategory) {
    if (!intakeRepository.existsByProgramAndAcademicYearAndAdmissionCategory(
        program, academicYear, admissionCategory)) {
      throw new ConflictException("The selected category has no intake for this program and year");
    }
  }

  @Transactional
  public IntakeResponse create(
      CreateIntakeRequest request,
      String institutionIdentifier,
      String programIdentifier,
      String academicYearIdentifier) {
    IntakeScope scope =
        resolveIntakeScope(institutionIdentifier, programIdentifier, academicYearIdentifier);
    AdmissionCategory category = findCategory(scope.institution(), request.admissionCategoryId());

    requireOpenAcademicYear(scope.academicYear(), "created");
    if (category.isArchive()) {
      throw new ConflictException("An intake cannot use an archived admission category");
    }
    if (intakeRepository.existsByProgramAndAcademicYearAndAdmissionCategory(
        scope.program(), scope.academicYear(), category)) {
      throw new ConflictException(DUPLICATE_INTAKE);
    }

    return IntakeResponse.fromIntake(
        save(buildIntake(scope, category, request.seats(), request.fee())));
  }

  @Transactional
  public List<IntakeResponse> usePreviousYear(
      String institutionIdentifier, String programIdentifier, String academicYearIdentifier) {
    IntakeScope scope =
        resolveIntakeScope(institutionIdentifier, programIdentifier, academicYearIdentifier);
    if (intakeRepository.existsByInstitutionAndProgramAndAcademicYear(
        scope.institution(), scope.program(), scope.academicYear())) {
      throw new ConflictException("Intake assigned already");
    }

    requireOpenAcademicYear(scope.academicYear(), "created");

    String previousYear = Integer.toString(scope.academicYear().getAcademicYear() - 1);
    AcademicYear sourceYear =
        academicYearRepository.findByIdentifier(scope.institution(), previousYear).stream()
            .findFirst()
            .orElse(null);
    if (sourceYear == null) {
      return List.of();
    }

    List<Intake> sourceIntakes =
        intakeRepository.listByProgramAndAcademicYear(
            scope.institution(), scope.program(), sourceYear, "");
    List<Intake> newIntakes =
        sourceIntakes.stream()
            .filter(intake -> !intake.getAdmissionCategory().isArchive())
            .map(
                intake ->
                    buildIntake(
                        scope, intake.getAdmissionCategory(), intake.getSeats(), intake.getFee()))
            .toList();
    if (newIntakes.isEmpty()) {
      return List.of();
    }

    try {
      return intakeRepository.saveAllAndFlush(newIntakes).stream()
          .map(IntakeResponse::fromIntake)
          .toList();
    } catch (DataIntegrityViolationException exception) {
      throw intakeSaveFailure(exception);
    }
  }

  @Transactional
  public IntakeResponse update(
      UpdateIntakeRequest request,
      String institutionIdentifier,
      String programIdentifier,
      String academicYearIdentifier,
      String admissionCategoryId) {
    IntakeScope scope =
        resolveIntakeScope(institutionIdentifier, programIdentifier, academicYearIdentifier);
    requireOpenAcademicYear(scope.academicYear(), "updated");

    Intake intake = findIntake(scope, admissionCategoryId);

    Integer seats = request.seats();
    if (seats != null) {
      intake.setSeats(seats);
    }

    BigDecimal fee = request.fee();
    if (fee != null) {
      intake.setFee(fee);
    }

    return IntakeResponse.fromIntake(intakeRepository.save(intake));
  }

  @Transactional
  public void delete(
      String institutionIdentifier,
      String programIdentifier,
      String academicYearIdentifier,
      String admissionCategoryId) {
    IntakeScope scope =
        resolveIntakeScope(institutionIdentifier, programIdentifier, academicYearIdentifier);
    requireOpenAcademicYear(scope.academicYear(), "deleted");

    intakeRepository.delete(findIntake(scope, admissionCategoryId));
  }

  @Transactional(readOnly = true)
  public @Nullable IntakeListing list(
      String institutionIdentifier,
      String programIdentifier,
      String academicYearIdentifier,
      @Nullable String search,
      boolean unassignedOnly) {
    IntakeScope scope =
        resolveIntakeScope(institutionIdentifier, programIdentifier, academicYearIdentifier);
    AcademicYear requestedYear = scope.academicYear();
    String searchTerm = search == null ? "" : search.strip();

    if (unassignedOnly) {
      List<AdmissionCategoryResponse> categories =
          admissionCategoryRepository
              .listUnassignedForIntake(
                  scope.institution(), scope.program(), requestedYear, searchTerm)
              .stream()
              .map(AdmissionCategoryResponse::from)
              .toList();
      return new IntakeListing(null, categories);
    }

    if (!intakeRepository.existsByInstitutionAndProgramAndAcademicYear(
        scope.institution(), scope.program(), requestedYear)) {
      return null;
    }

    List<IntakeResponse> intakes =
        intakeRepository
            .listByProgramAndAcademicYear(
                scope.institution(), scope.program(), requestedYear, searchTerm)
            .stream()
            .map(IntakeResponse::fromIntake)
            .toList();
    return new IntakeListing(requestedYear.getLabel(), intakes);
  }

  public record IntakeListing(@Nullable String academicYearLabel, List<?> items) {}

  private record IntakeScope(Institution institution, Program program, AcademicYear academicYear) {}

  private static void requireOpenAcademicYear(AcademicYear academicYear, String action) {
    if (academicYear.getStatus() == AcademicYear.Status.COMPLETED) {
      throw new ConflictException(
          "An intake cannot be " + action + " in a completed academic year");
    }
  }

  private IntakeScope resolveIntakeScope(
      String institutionIdentifier, String programIdentifier, String academicYearIdentifier) {
    Institution institution =
        institutionRepository
            .findByIdentifier(institutionIdentifier)
            .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));
    Program program =
        programRepository
            .findByIdentifierInInstitution(programIdentifier, institution)
            .orElseThrow(() -> new ResourceNotFoundException("Program not found"));
    AcademicYear academicYear =
        academicYearRepository.findByIdentifier(institution, academicYearIdentifier).stream()
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("Academic year not found"));
    return new IntakeScope(institution, program, academicYear);
  }

  private AdmissionCategory findCategory(Institution institution, String id) {
    return admissionCategoryRepository
        .findByInstitutionAndId(institution, id)
        .orElseThrow(() -> new ResourceNotFoundException("Admission category not found"));
  }

  private Intake findIntake(IntakeScope scope, String categoryId) {
    AdmissionCategory category = findCategory(scope.institution(), categoryId);
    return intakeRepository
        .findByInstitutionAndProgramAndAcademicYearAndAdmissionCategory(
            scope.institution(), scope.program(), scope.academicYear(), category)
        .orElseThrow(() -> new ResourceNotFoundException("Intake not found"));
  }

  private static Intake buildIntake(
      IntakeScope scope, AdmissionCategory category, int seats, BigDecimal fee) {
    return Intake.builder()
        .institution(scope.institution())
        .program(scope.program())
        .academicYear(scope.academicYear())
        .admissionCategory(category)
        .seats(seats)
        .fee(fee)
        .build();
  }

  private Intake save(Intake intake) {
    try {
      return intakeRepository.saveAndFlush(intake);
    } catch (DataIntegrityViolationException exception) {
      throw intakeSaveFailure(exception);
    }
  }

  private static RuntimeException intakeSaveFailure(DataIntegrityViolationException exception) {
    if (exception.getCause() instanceof ConstraintViolationException violation
        && "uk_admission_intake_program_year_category".equals(violation.getConstraintName())) {
      return new ConflictException(DUPLICATE_INTAKE);
    }
    return exception;
  }
}
