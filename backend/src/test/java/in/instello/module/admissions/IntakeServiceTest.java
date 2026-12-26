package in.instello.module.admissions;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import in.instello.common.exceptions.ConflictException;
import in.instello.module.academicYear.AcademicYear;
import in.instello.module.academicYear.AcademicYearRepository;
import in.instello.module.admissions.dto.intake.CreateIntakeRequest;
import in.instello.module.admissions.entity.AdmissionCategory;
import in.instello.module.admissions.repository.AdmissionCategoryRepository;
import in.instello.module.admissions.repository.IntakeRepository;
import in.instello.module.admissions.service.IntakeService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.program.Program;
import in.instello.module.program.ProgramRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class IntakeServiceTest {
  private final InstitutionRepository institutions = mock(InstitutionRepository.class);
  private final ProgramRepository programs = mock(ProgramRepository.class);
  private final AcademicYearRepository years = mock(AcademicYearRepository.class);
  private final AdmissionCategoryRepository categories = mock(AdmissionCategoryRepository.class);
  private final IntakeRepository intakes = mock(IntakeRepository.class);
  private final IntakeService service =
      new IntakeService(institutions, programs, years, categories, intakes);
  private final Institution institution = mock(Institution.class);
  private final Program program = mock(Program.class);
  private final AcademicYear year =
      AcademicYear.builder().status(AcademicYear.Status.ACTIVE).build();

  IntakeServiceTest() {
    when(institutions.findByIdentifier("campus")).thenReturn(Optional.of(institution));
    when(programs.findByIdentifierInInstitution("cs", institution))
        .thenReturn(Optional.of(program));
    when(years.findByIdentifier(institution, "2026")).thenReturn(List.of(year));
  }

  @Test
  void listsUnassignedCategoriesWithinTheRequestedScope() {
    var category = AdmissionCategory.builder().id("gov").name("Government").build();
    when(categories.listUnassignedForIntake(institution, program, year, "gov"))
        .thenReturn(List.of(category));
    var result =
        java.util.Objects.requireNonNull(service.list("campus", "cs", "2026", " gov ", true));
    assertThat(result.items()).hasSize(1);
    assertThat(result.academicYearLabel()).isNull();
  }

  @Test
  void rejectsArchivedCatalogCategoriesBeforeSaving() {
    var category = AdmissionCategory.builder().archive(true).build();
    when(categories.findByInstitutionAndId(institution, "gov")).thenReturn(Optional.of(category));
    var request = new CreateIntakeRequest("gov", 30, BigDecimal.ZERO);
    assertThatThrownBy(() -> service.create(request, "campus", "cs", "2026"))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("archived");
    verifyNoInteractions(intakes);
  }
}
