package in.instello.module.academicYear;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import in.instello.common.address.Address;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ForbiddenException;
import in.instello.module.academicPattern.entity.AcademicPattern;
import in.instello.module.academicPattern.entity.AcademicSystemType;
import in.instello.module.academicYear.dto.UpdateAcademicYearRequest;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.entity.InstitutionMember;
import in.instello.module.organization.entity.Organization;
import in.instello.module.organization.entity.OrganizationMember;
import in.instello.module.user.entity.AppAuthority;
import in.instello.module.user.entity.User;
import in.instello.support.PostgresJpaTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;

@PostgresJpaTest
@Import(AcademicYearService.class)
class AcademicYearServiceTest {
  private static final String OWNER = "owner@example.test";
  private static final String STAFF = "staff@example.test";
  @Autowired private EntityManager em;
  @Autowired private AcademicYearService service;
  private AcademicYear active;
  private AcademicYear upcoming;

  @BeforeEach
  void setup() {
    Address address =
        Address.builder()
            .lineOne("1 Main Road")
            .city("Pune")
            .state("MH")
            .postalCode("411001")
            .build();
    Organization org =
        Organization.builder()
            .name("Org")
            .email(OWNER)
            .phone("9000000000")
            .address(address)
            .build();
    em.persist(org);
    User owner = User.builder().email(OWNER).build();
    User staff = User.builder().email(STAFF).build();
    em.persist(owner);
    em.persist(staff);
    em.persist(
        OrganizationMember.builder()
            .organization(org)
            .user(owner)
            .role(AppAuthority.ROLE_OWNER)
            .build());
    AcademicPattern pattern =
        AcademicPattern.builder()
            .organization(org)
            .name("Annual")
            .durationInYears(3)
            .systemType(AcademicSystemType.ANNUAL)
            .build();
    em.persist(pattern);
    Institution institution =
        Institution.builder()
            .organization(org)
            .academicPattern(pattern)
            .name("North")
            .slug("north")
            .code("N01")
            .address(address)
            .build();
    service.initialize(institution);
    service.initialize(institution);
    em.persist(institution);
    em.persist(InstitutionMember.builder().institution(institution).user(staff).build());
    em.flush();
    var years = institution.getAcademicYear().stream().toList();
    assertThat(years).hasSize(4);
    active = years.get(2);
    upcoming = years.get(3);
    em.clear();
  }

  @Test
  void advancesCalendarAndKeepsHistory() {
    assertThat(active.getEndDate().plusDays(1)).isEqualTo(upcoming.getStartDate());
    assertThat(
            service
                .list(STAFF, "north", AcademicYear.Status.COMPLETED, null, PageRequest.of(0, 10))
                .totalElements())
        .isEqualTo(2);
    service.complete(OWNER, "north", active.getLabel());
    em.flush();
    em.clear();
    assertThat(service.get(OWNER, "north", active.getId()).status())
        .isEqualTo(AcademicYear.Status.COMPLETED);
    assertThat(service.get(STAFF, "north", upcoming.getId()).status())
        .isEqualTo(AcademicYear.Status.ACTIVE);
    assertThat(
            service
                .list(OWNER, "north", AcademicYear.Status.UPCOMING, null, PageRequest.of(0, 10))
                .totalElements())
        .isOne();
    assertThatThrownBy(() -> service.complete(OWNER, "north", active.getId()))
        .isInstanceOf(ConflictException.class);
  }

  @Test
  void rejectsOverlappingDates() {
    var request = new UpdateAcademicYearRequest(null, null, upcoming.getStartDate());
    assertThatThrownBy(() -> service.update(OWNER, "north", active.getId(), request))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("overlap");
  }

  @Test
  void rejectsUnrelatedReader() {
    assertThatThrownBy(() -> service.get("other@example.test", "north", active.getId()))
        .isInstanceOf(ForbiddenException.class);
  }

  @Test
  void rejectsMemberWrite() {
    assertThatThrownBy(() -> service.complete(STAFF, "north", active.getId()))
        .isInstanceOf(ForbiddenException.class);
  }
}
