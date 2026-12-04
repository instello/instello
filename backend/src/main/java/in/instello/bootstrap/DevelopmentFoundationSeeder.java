package in.instello.bootstrap;

import in.instello.common.address.dto.AddressRequest;
import in.instello.module.academicPattern.repository.AcademicPatternRepository;
import in.instello.module.institution.InstitutionService;
import in.instello.module.institution.dto.CreateInstitutionRequest;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.organization.OrganizationMembershipService;
import in.instello.module.organization.OrganizationService;
import in.instello.module.organization.entity.Organization;
import in.instello.module.organization.repository.OrganizationRepository;
import in.instello.module.user.entity.AppAuthority;
import in.instello.module.user.entity.Authority;
import in.instello.module.user.entity.User;
import in.instello.module.user.entity.UserProfile;
import in.instello.module.user.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import net.datafaker.Faker;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Creates shared development fixtures before seeders in individual modules. */
@Component
@Order(0)
@Profile("dev & !prod & !production")
@RequiredArgsConstructor
public class DevelopmentFoundationSeeder implements ApplicationRunner {

  private static final String PASSWORD_HASH =
      "$2y$10$6MwuaEyRNfOlOrkv8x/F8u9eZoklod/T1dRoQ.T6Ij0TDJuL1SEGK";

  private static final List<Fixture> FIXTURES =
      List.of(
          new Fixture(
              "rajamatha+test@instello.in",
              "Mahishmathi Samrajyam",
              "mahishmathi-institute@example.test",
              List.of(
                  new InstitutionFixture("mahishmathi-institute", "Engineering"),
                  new InstitutionFixture("mahishmathi-polytechnic", "Diploma"))),
          new Fixture(
              "jesse+test@instello.in",
              "Cook Empire Buisness",
              "cook-empire-college@example.test",
              List.of(
                  new InstitutionFixture("cook-empire-college", "Engineering"),
                  new InstitutionFixture("cook-empire-polytechnic", "Diploma"))));

  private final UserRepository users;
  private final OrganizationRepository organizations;
  private final AcademicPatternRepository patterns;
  private final InstitutionRepository institutions;
  private final OrganizationService organizationService;
  private final OrganizationMembershipService memberships;
  private final InstitutionService institutionService;

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    Faker faker = new Faker(Locale.forLanguageTag("en-IN"));
    for (Fixture fixture : FIXTURES) {
      seed(fixture, faker);
    }
  }

  public static List<String> institutionSlugs() {
    return FIXTURES.stream()
        .flatMap(fixture -> fixture.institutions().stream())
        .map(InstitutionFixture::slug)
        .toList();
  }

  private void seed(Fixture fixture, Faker faker) {
    var existingOwner = users.findByEmailIgnoreCase(fixture.ownerEmail());

    User owner;
    Organization organization;
    if (existingOwner.isPresent()) {
      owner = existingOwner.orElseThrow();
      organization =
          organizations
              .findByCreatedByAndEmail(owner, fixture.contactEmail())
              .orElseThrow(
                  () ->
                      new IllegalStateException(
                          "Development seed email already belongs to another account: "
                              + fixture.ownerEmail()));
    } else {
      owner = createOwner(fixture, faker);
      organization =
          organizationService.create(
              fixture.organizationName(),
              fixture.contactEmail(),
              faker.phoneNumber().phoneNumber(),
              fakeAddress(faker).toAddress(),
              owner);
    }

    memberships.ensureMember(owner, organization, AppAuthority.ROLE_OWNER);
    for (InstitutionFixture institution : fixture.institutions()) {
      seedInstitution(organization, institution, faker);
    }
  }

  private void seedInstitution(Organization organization, InstitutionFixture fixture, Faker faker) {
    var institution = institutions.findByIdOrSlug(fixture.slug(), fixture.slug());
    if (institution.isPresent()) {
      if (!institution.orElseThrow().getOrganization().getId().equals(organization.getId())) {
        throw new IllegalStateException(
            "Development institution slug is already in use: " + fixture.slug());
      }
      return;
    }

    var pattern =
        patterns
            .findByOrganization_IdAndName(organization.getId(), fixture.patternName())
            .orElseThrow(
                () ->
                    new IllegalStateException(
                        "Development academic pattern is missing for "
                            + fixture.slug()
                            + ": "
                            + fixture.patternName()));
    institutionService.create(
        new CreateInstitutionRequest(
            faker.university().name(),
            fixture.slug().toUpperCase(Locale.ROOT) + "-" + faker.numerify("#####"),
            fixture.slug(),
            fakeAddress(faker),
            pattern.getId()),
        organization.getId());
  }

  private static AddressRequest fakeAddress(Faker faker) {
    var address = faker.address();
    return new AddressRequest(
        address.streetAddress(),
        null,
        address.city(),
        address.state(),
        Integer.toString(faker.number().numberBetween(100_000, 1_000_000)));
  }

  private User createOwner(Fixture fixture, Faker faker) {
    User owner =
        User.builder()
            .email(fixture.ownerEmail())
            .passwordHash(PASSWORD_HASH)
            .emailVerifiedAt(Instant.now())
            .build();
    owner.setAuthorities(
        List.of(Authority.builder().user(owner).authority(AppAuthority.ROLE_OWNER).build()));
    var name = faker.name();
    owner.setUserProfile(
        UserProfile.builder()
            .user(owner)
            .firstName(name.firstName())
            .lastName(name.lastName())
            .build());
    return users.save(owner);
  }

  private record Fixture(
      String ownerEmail,
      String organizationName,
      String contactEmail,
      List<InstitutionFixture> institutions) {}

  private record InstitutionFixture(String slug, String patternName) {}
}
