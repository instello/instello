package in.instello.module.program;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import in.instello.common.address.Address;
import in.instello.common.responses.PageResponse;
import in.instello.module.academicPattern.entity.AcademicPattern;
import in.instello.module.academicPattern.entity.AcademicSystemType;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.organization.entity.Organization;
import in.instello.module.program.dto.ProgramResponse;
import in.instello.support.PostgresJpaTest;
import jakarta.persistence.EntityManager;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@PostgresJpaTest
class ProgramRepositoryTest {

  @Autowired private ProgramRepository programRepository;
  @Autowired private InstitutionRepository institutionRepository;
  @Autowired private EntityManager entityManager;

  private ProgramService service;
  private Institution institutionA;
  private Institution institutionB;
  private Program computerA;
  private Program computerB;
  private Program itInB;

  @BeforeEach
  void setUp() {
    service = new ProgramService(institutionRepository, programRepository);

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

    institutionA = institution(organization, "college-a");
    institutionB = institution(organization, "college-b");

    computerA = program(institutionA, "Computer Engineering", "cs", false);
    program(institutionA, "Mechanical Engineering", "me", false);
    program(institutionA, "Civil Engineering", "civil", true);
    computerB = program(institutionB, "Computer Science", "cs", false);
    itInB = program(institutionB, "Information Technology", "it", false);

    entityManager.flush();
    entityManager.clear();
  }

  // ---------- lookup and isolation ----------

  @Test
  void findsAProgramByIdOrAliasIgnoringCaseWithinItsInstitution() {
    assertThat(programRepository.findByIdentifierInInstitution("CS", institutionA))
        .map(Program::getId)
        .contains(computerA.getId());
    assertThat(programRepository.findByIdentifierInInstitution(computerA.getId(), institutionA))
        .map(Program::getId)
        .contains(computerA.getId());
  }

  @Test
  void doesNotFindAnotherInstitutionsProgramByIdOrAlias() {
    assertThat(programRepository.findByIdentifierInInstitution(itInB.getId(), institutionA))
        .isEmpty();
    assertThat(programRepository.findByIdentifierInInstitution("it", institutionA)).isEmpty();
    assertThat(programRepository.findByIdentifierInInstitution(computerB.getId(), institutionA))
        .isEmpty();
  }

  @Test
  void theSameAliasIsAllowedInDifferentInstitutions() {
    assertThat(programRepository.findByIdentifierInInstitution("cs", institutionA))
        .map(Program::getId)
        .contains(computerA.getId());
    assertThat(programRepository.findByIdentifierInInstitution("cs", institutionB))
        .map(Program::getId)
        .contains(computerB.getId());
  }

  @Test
  void aliasExistenceIsCheckedPerInstitutionIgnoringCase() {
    assertThat(programRepository.existsByInstitutionAndAliasIgnoreCase(institutionA, "CS"))
        .isTrue();
    assertThat(programRepository.existsByInstitutionAndAliasIgnoreCase(institutionA, "it"))
        .isFalse();
  }

  @Test
  void duplicateAliasInTheSameInstitutionIsRejectedByTheAliasConstraint() {
    Program duplicate = build(institutionA, "Another", "cs", false);

    assertThatThrownBy(() -> programRepository.saveAndFlush(duplicate))
        .isInstanceOf(DataIntegrityViolationException.class)
        .cause()
        .isInstanceOfSatisfying(
            ConstraintViolationException.class,
            violation ->
                assertThat(violation.getConstraintName()).isEqualTo(Program.UNIQUE_PROGRAM_ALIAS));
  }

  // ---------- lists ----------

  @Test
  void activeListExcludesArchivedAndOtherInstitutionsAndPaginates() {
    PageResponse<ProgramResponse> first =
        service.listByScope(
            institutionA.getId(), false, null, PageRequest.of(0, 1, Sort.by("name")));

    assertThat(first.content()).extracting(ProgramResponse::alias).containsExactly("cs");
    assertThat(first.totalElements()).isEqualTo(2);
    assertThat(first.totalPages()).isEqualTo(2);
  }

  @Test
  void archivedListReturnsOnlyArchivedPrograms() {
    PageResponse<ProgramResponse> page =
        service.listByScope(institutionA.getId(), true, null, PageRequest.of(0, 10));

    assertThat(page.content()).extracting(ProgramResponse::alias).containsExactly("civil");
  }

  @Test
  void searchMatchesNameOrAliasIgnoringCaseAndReturnsEachProgramOnce() {
    PageResponse<ProgramResponse> page =
        service.listByScope(
            institutionA.getId(), false, "ME", PageRequest.of(0, 10, Sort.by("name")));

    assertThat(page.content()).extracting(ProgramResponse::alias).containsExactly("me");
  }

  // ---------- helpers ----------

  private Institution institution(Organization organization, String slug) {
    AcademicPattern pattern =
        AcademicPattern.builder()
            .organization(organization)
            .name("Pattern " + slug)
            .durationInYears(1)
            .systemType(AcademicSystemType.SEMESTER)
            .build();
    entityManager.persist(pattern);

    Institution institution =
        Institution.builder()
            .name(slug)
            .slug(slug)
            .code(slug)
            .organization(organization)
            .academicPattern(pattern)
            .address(organization.getAddress())
            .build();
    entityManager.persist(institution);
    return institution;
  }

  private Program program(Institution institution, String name, String alias, boolean archived) {
    Program program = build(institution, name, alias, archived);
    entityManager.persist(program);
    return program;
  }

  private static Program build(
      Institution institution, String name, String alias, boolean archived) {
    return Program.builder()
        .institution(institution)
        .name(name)
        .alias(alias)
        .archive(archived)
        .build();
  }
}
