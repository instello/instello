package in.instello.module.institution;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import in.instello.common.address.Address;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.academicPattern.entity.AcademicPattern;
import in.instello.module.academicPattern.entity.AcademicSystemType;
import in.instello.module.academicPattern.service.AcademicPatternService;
import in.instello.module.academicYear.AcademicYearService;
import in.instello.module.institution.dto.UpdateInstitutionDetailsRequest;
import in.instello.module.institution.entity.Institution;
import in.instello.module.organization.entity.Organization;
import in.instello.support.PostgresJpaTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@PostgresJpaTest
@Import({InstitutionService.class, AcademicYearService.class})
class InstitutionIdentifierTest {

  @Autowired private EntityManager entityManager;
  @Autowired private InstitutionService institutions;
  @MockitoBean private AcademicPatternService academicPatternService;

  @Test
  void resolvesEachIdentifierAndRejectsAmbiguousAndMissingValues() {
    Organization organization =
        Organization.builder()
            .name("Test organization")
            .email("test@example.test")
            .phone("9000000000")
            .address(address())
            .build();
    entityManager.persist(organization);
    Institution north = createInstitution(organization, "north", "N-001");
    Institution south = createInstitution(organization, "south", "north");
    entityManager.flush();
    entityManager.clear();

    assertThat(updateName(north.getId(), "By ID")).isEqualTo(north.getId());
    assertThat(updateName(" N-001 ", "By code")).isEqualTo(north.getId());
    assertThat(updateName("south", "By slug")).isEqualTo(south.getId());
    assertThatThrownBy(() -> updateName("north", "Ambiguous"))
        .isInstanceOf(ConflictException.class);
    assertThatThrownBy(() -> updateName("missing", "Missing"))
        .isInstanceOf(ResourceNotFoundException.class);
    assertThat(entityManager.find(Institution.class, north.getId()).getName()).isEqualTo("By code");
  }

  private String updateName(String identifier, String name) {
    return institutions
        .updateDetails(new UpdateInstitutionDetailsRequest(name, null), identifier)
        .id();
  }

  private Institution createInstitution(Organization organization, String slug, String code) {
    AcademicPattern pattern =
        AcademicPattern.builder()
            .organization(organization)
            .name(slug)
            .durationInYears(1)
            .systemType(AcademicSystemType.ANNUAL)
            .build();
    entityManager.persist(pattern);
    Institution institution =
        Institution.builder()
            .organization(organization)
            .academicPattern(pattern)
            .name(slug)
            .slug(slug)
            .code(code)
            .address(address())
            .build();
    entityManager.persist(institution);
    return institution;
  }

  private static Address address() {
    return Address.builder()
        .lineOne("1 Main Road")
        .city("Pune")
        .state("MH")
        .postalCode("411001")
        .build();
  }
}
