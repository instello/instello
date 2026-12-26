package in.instello.bootstrap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import in.instello.module.academicPattern.service.AcademicPatternSeedService;
import in.instello.module.academicPattern.service.AcademicPatternService;
import in.instello.module.academicPattern.service.AcademicStageService;
import in.instello.module.academicYear.AcademicYearService;
import in.instello.module.institution.InstitutionService;
import in.instello.module.organization.OrganizationMembershipService;
import in.instello.module.organization.OrganizationService;
import in.instello.module.program.ProgramDevelopmentSeeder;
import in.instello.module.program.ProgramRepository;
import in.instello.module.program.ProgramService;
import in.instello.module.programClass.ProgramClass;
import in.instello.module.programClass.ProgramClassRepository;
import in.instello.module.programSubject.ProgramSubjectDevelopmentSeeder;
import in.instello.module.programSubject.entity.ProgramSubject;
import in.instello.module.programSubject.repository.ProgramSubjectRepository;
import in.instello.module.programSubject.service.ProgramSubjectService;
import in.instello.module.programSubject.service.SubjectTypeService;
import in.instello.module.subjectCatalog.SubjectCatalogDevelopmentSeeder;
import in.instello.module.subjectCatalog.SubjectCatalogService;
import in.instello.module.subjectCatalog.SubjectRepository;
import in.instello.support.PostgresJpaTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

@PostgresJpaTest
@ActiveProfiles("dev")
@Import({
  DevelopmentFoundationSeeder.class,
  AcademicPatternSeedService.class,
  AcademicPatternService.class,
  AcademicStageService.class,
  InstitutionService.class,
  AcademicYearService.class,
  OrganizationMembershipService.class,
  OrganizationService.class,
  ProgramDevelopmentSeeder.class,
  ProgramService.class,
  SubjectCatalogDevelopmentSeeder.class,
  SubjectCatalogService.class,
  ProgramSubjectDevelopmentSeeder.class,
  ProgramSubjectService.class,
  SubjectTypeService.class
})
class AcademicDevelopmentSeedersTest {

  @Autowired private ProgramRepository programs;
  @Autowired private ProgramClassRepository classes;
  @Autowired private SubjectRepository subjects;
  @Autowired private ProgramSubjectRepository allocations;
  @Autowired private ProgramDevelopmentSeeder programSeeder;
  @Autowired private SubjectCatalogDevelopmentSeeder catalogSeeder;
  @Autowired private ProgramSubjectDevelopmentSeeder allocationSeeder;
  @Autowired private EntityManager entityManager;

  @Test
  void classAliasesAreUniqueWithinAProgramAcrossStages() {
    var fixtures = allocations.findAll();
    ProgramSubject first = fixtures.getFirst();
    ProgramSubject otherProgram =
        fixtures.stream()
            .filter(row -> row.getInstitution().getId().equals(first.getInstitution().getId()))
            .filter(row -> !row.getProgram().getId().equals(first.getProgram().getId()))
            .findFirst()
            .orElseThrow();

    classes.saveAndFlush(classFor(first, first));
    assertThat(classes.existsByProgramAndAlias(first.getProgram(), "section-a")).isTrue();
    assertThat(classes.existsByProgramAndAlias(otherProgram.getProgram(), "section-a")).isFalse();
    classes.saveAndFlush(classFor(otherProgram, otherProgram));

    assertThatThrownBy(() -> classes.saveAndFlush(classFor(first, otherProgram)))
        .isInstanceOf(DataIntegrityViolationException.class)
        .hasMessageContaining(ProgramClass.UNIQUE_PROGRAM_CLASS_PROGRAM_ALIAS);
  }

  private static ProgramClass classFor(ProgramSubject programFixture, ProgramSubject stageFixture) {
    return ProgramClass.builder()
        .institution(programFixture.getInstitution())
        .program(programFixture.getProgram())
        .academicStage(stageFixture.getAcademicStage())
        .name("Section A")
        .alias("section-a")
        .build();
  }

  @Test
  void seedsTwoProgramsUnderEachDevelopmentInstitution() {
    var seeded = programs.findAll();
    assertThat(seeded).hasSize(8);
    for (String slug : DevelopmentFoundationSeeder.institutionSlugs()) {
      assertThat(seeded)
          .filteredOn(program -> program.getInstitution().getSlug().equals(slug))
          .extracting(program -> program.getAlias())
          .containsExactlyInAnyOrder("demo-program-1", "demo-program-2");
    }
    assertThat(seeded).allSatisfy(program -> assertThat(program.getName()).isNotBlank());
  }

  @Test
  void seedsTwoCatalogSubjectsPerInstitutionWithUniqueCodesAliasesAndColors() {
    var seeded = subjects.findAll();
    assertThat(seeded).hasSize(8);
    assertThat(seeded).extracting(subject -> subject.getCode()).doesNotHaveDuplicates();
    assertThat(seeded).extracting(subject -> subject.getAlias()).doesNotHaveDuplicates();
    assertThat(seeded).extracting(subject -> subject.getColorHash()).doesNotHaveDuplicates();
    for (String slug : DevelopmentFoundationSeeder.institutionSlugs()) {
      assertThat(seeded)
          .filteredOn(subject -> subject.getInstitution().getSlug().equals(slug))
          .extracting(subject -> subject.getAlias())
          .containsExactlyInAnyOrder(
              SubjectCatalogDevelopmentSeeder.subjectAlias(slug, 1),
              SubjectCatalogDevelopmentSeeder.subjectAlias(slug, 2));
    }
  }

  @Test
  void allocatesSubjectsToLocalProgramsStagesAndBuiltInTypes() {
    var seeded = allocations.findAll();
    assertThat(seeded).hasSize(16);
    for (String slug : DevelopmentFoundationSeeder.institutionSlugs()) {
      assertThat(seeded)
          .filteredOn(allocation -> allocation.getInstitution().getSlug().equals(slug))
          .extracting(
              allocation -> allocation.getProgram().getAlias(),
              allocation -> allocation.getAcademicStage().getAlias(),
              allocation -> allocation.getSubjectType().getName(),
              allocation -> allocation.isArchive())
          .containsExactlyInAnyOrder(
              tuple("demo-program-1", "s1", "theory", false),
              tuple("demo-program-1", "s1", "practical", false),
              tuple("demo-program-2", "s2", "theory", false),
              tuple("demo-program-2", "s2", "practical", true));
    }
    assertThat(seeded)
        .allSatisfy(
            allocation -> {
              String institutionId = allocation.getInstitution().getId();
              assertThat(allocation.getProgram().getInstitution().getId()).isEqualTo(institutionId);
              assertThat(allocation.getSubject().getInstitution().getId()).isEqualTo(institutionId);
              assertThat(allocation.getSubjectType().getInstitution().getId())
                  .isEqualTo(institutionId);
              assertThat(allocation.getSubjectType().isBuiltIn()).isTrue();
              assertThat(allocation.getAcademicStage().getAcademicPattern().getId())
                  .isEqualTo(allocation.getInstitution().getAcademicPattern().getId());
            });
  }

  @Test
  void rerunningFixturesRestoresMissingAllocationsAndPreservesTesterEdits() {
    var program = programs.findAll().getFirst();
    program.setName("Edited test program");
    var subject = subjects.findAll().getFirst();
    subject.setDescription("Edited test subject");

    var editedAllocation =
        allocations.findAll().stream().filter(row -> row.isArchive()).findFirst().orElseThrow();
    editedAllocation.setArchive(false);
    var deletedAllocation =
        allocations.findAll().stream()
            .filter(row -> !row.getId().equals(editedAllocation.getId()))
            .findFirst()
            .orElseThrow();
    String deletedSubjectId = deletedAllocation.getSubject().getId();
    String deletedTypeId = deletedAllocation.getSubjectType().getId();
    allocations.delete(deletedAllocation);
    entityManager.flush();
    entityManager.clear();

    var args = new DefaultApplicationArguments();
    programSeeder.run(args);
    catalogSeeder.run(args);
    allocationSeeder.run(args);
    entityManager.flush();
    entityManager.clear();

    assertThat(programs.count()).isEqualTo(8);
    assertThat(subjects.count()).isEqualTo(8);
    assertThat(allocations.count()).isEqualTo(16);
    assertThat(programs.findById(program.getId()).orElseThrow().getName())
        .isEqualTo("Edited test program");
    assertThat(subjects.findById(subject.getId()).orElseThrow().getDescription())
        .isEqualTo("Edited test subject");
    assertThat(allocations.findById(editedAllocation.getId()).orElseThrow().isArchive()).isFalse();
    assertThat(allocations.findAll())
        .anySatisfy(
            row -> {
              assertThat(row.getSubject().getId()).isEqualTo(deletedSubjectId);
              assertThat(row.getSubjectType().getId()).isEqualTo(deletedTypeId);
              assertThat(row.getId()).isNotEqualTo(deletedAllocation.getId());
            });
  }
}
