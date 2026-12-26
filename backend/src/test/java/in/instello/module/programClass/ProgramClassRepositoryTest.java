package in.instello.module.programClass;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import in.instello.common.address.Address;
import in.instello.module.academicPattern.entity.AcademicPattern;
import in.instello.module.academicPattern.entity.AcademicStage;
import in.instello.module.academicPattern.entity.AcademicSystemType;
import in.instello.module.institution.entity.Institution;
import in.instello.module.organization.entity.Organization;
import in.instello.module.program.Program;
import in.instello.support.PostgresJpaTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

@PostgresJpaTest
class ProgramClassRepositoryTest {

  @Autowired private ProgramClassRepository repository;
  @Autowired private EntityManager entityManager;

  private Institution institution;
  private Program programA;
  private Program programB;
  private AcademicStage stage;
  private ProgramClass sectionA;

  @BeforeEach
  void setUp() {
    Organization organization =
        Organization.builder()
            .name("Test organization")
            .email("organization@example.test")
            .phone("9000000000")
            .address(
                Address.builder()
                    .lineOne("1 Main Road")
                    .city("Pune")
                    .state("MH")
                    .postalCode("411001")
                    .build())
            .build();
    entityManager.persist(organization);

    AcademicPattern pattern =
        AcademicPattern.builder()
            .organization(organization)
            .name("Pattern A")
            .durationInYears(1)
            .systemType(AcademicSystemType.SEMESTER)
            .build();
    entityManager.persist(pattern);

    stage =
        AcademicStage.builder()
            .academicPattern(pattern)
            .name("Sem 1")
            .alias("s1")
            .sequenceNumber(1)
            .yearNumber(1)
            .build();
    entityManager.persist(stage);

    institution =
        Institution.builder()
            .name("test-a")
            .slug("test-a")
            .code("test-a")
            .organization(organization)
            .academicPattern(pattern)
            .address(organization.getAddress())
            .build();
    entityManager.persist(institution);

    programA = persistProgram("Computer Engineering", "computer-engineering");
    programB = persistProgram("Mechanical Engineering", "mechanical-engineering");
    sectionA = persistClass(programA, "section a", "sec-a");

    entityManager.flush();
    entityManager.clear();
  }

  @Test
  void findByIdOrAliasFindsByIdAndByAliasIgnoringCase() {
    assertThat(
            repository.findByIdOrAliasInInstitution(
                sectionA.getId(), sectionA.getId(), institution, programA))
        .isPresent();
    assertThat(repository.findByIdOrAliasInInstitution("SEC-A", "SEC-A", institution, programA))
        .isPresent();
  }

  @Test
  void findByIdOrAliasDoesNotReturnClassFromAnotherProgram() {
    assertThat(repository.findByIdOrAliasInInstitution("sec-a", "sec-a", institution, programB))
        .isEmpty();
  }

  @Test
  void existsByNameIsScopedToProgram() {
    assertThat(repository.existsByNameInProgramAndInstitution("section a", programA, institution))
        .isTrue();
    assertThat(repository.existsByNameInProgramAndInstitution("section a", programB, institution))
        .isFalse();
  }

  @Test
  void existsByProgramAndAliasIsScopedToProgram() {
    assertThat(repository.existsByProgramAndAlias(programA, "sec-a")).isTrue();
    assertThat(repository.existsByProgramAndAlias(programB, "sec-a")).isFalse();
  }

  @Test
  void duplicateAliasInSameProgramIsRejectedByDatabase() {
    ProgramClass duplicate =
        ProgramClass.builder()
            .institution(institution)
            .program(programA)
            .academicStage(stage)
            .name("section b")
            .alias("sec-a")
            .build();

    assertThatThrownBy(() -> repository.saveAndFlush(duplicate))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  private Program persistProgram(String name, String alias) {
    Program program = Program.builder().institution(institution).name(name).alias(alias).build();
    entityManager.persist(program);
    return program;
  }

  private ProgramClass persistClass(Program program, String name, String alias) {
    ProgramClass programClass =
        ProgramClass.builder()
            .institution(institution)
            .program(program)
            .academicStage(stage)
            .name(name)
            .alias(alias)
            .build();
    entityManager.persist(programClass);
    return programClass;
  }
}
