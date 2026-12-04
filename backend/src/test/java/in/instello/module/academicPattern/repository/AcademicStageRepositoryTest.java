package in.instello.module.academicPattern.repository;

import static org.assertj.core.api.Assertions.assertThat;

import in.instello.common.address.Address;
import in.instello.module.academicPattern.entity.AcademicPattern;
import in.instello.module.academicPattern.entity.AcademicStage;
import in.instello.module.academicPattern.entity.AcademicSystemType;
import in.instello.module.institution.entity.Institution;
import in.instello.module.organization.entity.Organization;
import in.instello.support.PostgresJpaTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@PostgresJpaTest
class AcademicStageRepositoryTest {

  @Autowired private AcademicStageRepository academicStageRepository;
  @Autowired private EntityManager entityManager;

  @Test
  void findByIdOrAliasInInstitution_ReturnsOnlyStagesInThatInstitution() {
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

    AcademicStage stageA = createStage(organization, "Pattern A");
    AcademicStage stageB = createStage(organization, "Pattern B");
    Institution institutionA = createInstitution("test-a", stageA.getAcademicPattern());
    createInstitution("test-b", stageB.getAcademicPattern());
    entityManager.flush();
    entityManager.clear();

    assertThat(academicStageRepository.findByIdOrAliasInInstitution(institutionA, stageA.getId()))
        .map(AcademicStage::getId)
        .contains(stageA.getId());
    assertThat(academicStageRepository.findByIdOrAliasInInstitution(institutionA, "s1"))
        .map(AcademicStage::getId)
        .contains(stageA.getId());

    assertThat(academicStageRepository.findByIdOrAliasInInstitution(institutionA, stageB.getId()))
        .isEmpty();
    assertThat(academicStageRepository.findByIdOrAliasInInstitution(institutionA, "missing"))
        .isEmpty();
  }

  private AcademicStage createStage(Organization organization, String name) {
    AcademicPattern pattern =
        AcademicPattern.builder()
            .organization(organization)
            .name(name)
            .durationInYears(1)
            .systemType(AcademicSystemType.SEMESTER)
            .build();
    entityManager.persist(pattern);

    AcademicStage stage =
        AcademicStage.builder()
            .academicPattern(pattern)
            .name("Sem 1")
            .alias("s1")
            .sequenceNumber(1)
            .yearNumber(1)
            .build();
    entityManager.persist(stage);
    return stage;
  }

  private Institution createInstitution(String slug, AcademicPattern pattern) {
    Organization organization = pattern.getOrganization();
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
}
