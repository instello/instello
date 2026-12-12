package in.instello.module.subjectCatalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import in.instello.common.address.Address;
import in.instello.common.responses.PageResponse;
import in.instello.module.academicPattern.entity.AcademicPattern;
import in.instello.module.academicPattern.entity.AcademicSystemType;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.organization.entity.Organization;
import in.instello.module.subjectCatalog.dto.SubjectResponse;
import in.instello.support.PostgresJpaTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@PostgresJpaTest
class SubjectRepositoryTest {

  @Autowired private SubjectRepository subjectRepository;
  @Autowired private InstitutionRepository institutionRepository;
  @Autowired private EntityManager entityManager;

  private SubjectCatalogService service;
  private Institution institutionA;
  private Subject physics;
  private Subject mathsInB;

  @BeforeEach
  void setUp() {
    service = new SubjectCatalogService(institutionRepository, subjectRepository);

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
    Institution institutionB = institution(organization, "college-b");

    physics = subject(institutionA, "PHY101", "phy", "#E53935", false);
    subject(institutionA, "CHE101", "chem", "#43A047", false);
    subject(institutionA, "BIO101", "bio", "#FB8C00", true);
    mathsInB = subject(institutionB, "MAT201", "maths", "#1E88E5", false);

    entityManager.flush();
    entityManager.clear();
  }

  @Test
  void findsSubjectByAliasOrIdWithinItsInstitution() {
    assertThat(subjectRepository.findByIdOrAliasAndInstitution("phy", "phy", institutionA))
        .map(Subject::getId)
        .contains(physics.getId());
    assertThat(
            subjectRepository.findByIdOrAliasAndInstitution(
                physics.getId(), physics.getId(), institutionA))
        .map(Subject::getId)
        .contains(physics.getId());
  }

  // Bug: the derived query is parsed as id = ? OR (alias = ? AND institution = ?),
  // so a subject id from another institution is returned. Remove @Disabled after the fix.
  @Disabled("Known bug: findByIdOrAliasAndInstitution parses as id OR (alias AND institution)")
  @Test
  void subjectIdFromAnotherInstitutionIsNotFound() {
    assertThat(
            subjectRepository.findByIdOrAliasAndInstitution(
                mathsInB.getId(), mathsInB.getId(), institutionA))
        .isEmpty();
  }

  @Test
  void duplicateAliasIsRejected() {
    Subject duplicateAlias = build(institutionA, "PHY201", "phy", "#000001", false);

    assertThatThrownBy(() -> subjectRepository.saveAndFlush(duplicateAlias))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void duplicateCodeIsRejected() {
    Subject duplicateCode = build(institutionA, "PHY101", "phy2", "#000002", false);

    assertThatThrownBy(() -> subjectRepository.saveAndFlush(duplicateCode))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void activeListExcludesArchivedAndOtherInstitutionsAndPaginates() {
    PageResponse<SubjectResponse> first =
        service.list(institutionA.getId(), null, PageRequest.of(0, 1, Sort.by("code")));

    assertThat(first.content()).extracting(SubjectResponse::code).containsExactly("CHE101");
    assertThat(first.totalElements()).isEqualTo(2);
    assertThat(first.totalPages()).isEqualTo(2);
  }

  @Test
  void archivedListReturnsOnlyArchivedSubjects() {
    PageResponse<SubjectResponse> page =
        service.listArchives(institutionA.getId(), null, PageRequest.of(0, 10));

    assertThat(page.content()).extracting(SubjectResponse::code).containsExactly("BIO101");
  }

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

  private Subject subject(
      Institution institution, String code, String alias, String colorHash, boolean archived) {
    Subject subject = build(institution, code, alias, colorHash, archived);
    entityManager.persist(subject);
    return subject;
  }

  private static Subject build(
      Institution institution, String code, String alias, String colorHash, boolean archived) {
    return Subject.builder()
        .institution(institution)
        .name(code)
        .code(code)
        .alias(alias)
        .colorHash(colorHash)
        .archive(archived)
        .build();
  }
}