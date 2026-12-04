package in.instello.module.subjectCatalog;

import in.instello.bootstrap.DevelopmentFoundationSeeder;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.subjectCatalog.dto.CreateSubjectRequest;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import net.datafaker.Faker;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev & !prod & !production")
@Order(100)
@RequiredArgsConstructor
public class SubjectCatalogDevelopmentSeeder implements ApplicationRunner {

  private static final int SUBJECT_COUNT = 2;

  private final InstitutionRepository institutionRepository;
  private final SubjectRepository subjectRepository;
  private final SubjectCatalogService subjectCatalogService;

  public static String subjectAlias(String institutionSlug, int number) {
    return "demo-" + institutionSlug + "-subject-" + number;
  }

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    Faker faker = new Faker(Locale.forLanguageTag("en-IN"));
    for (String slug : DevelopmentFoundationSeeder.institutionSlugs()) {
      var institution =
          institutionRepository
              .findByIdOrSlug(slug, slug)
              .orElseThrow(
                  () ->
                      new IllegalStateException("Development institution was not seeded: " + slug));
      for (int number = 1; number <= SUBJECT_COUNT; number++) {
        String alias = subjectAlias(slug, number);
        if (subjectRepository.findByIdOrAliasAndInstitution(alias, alias, institution).isEmpty()) {
          subjectCatalogService.create(
              new CreateSubjectRequest(
                  faker.educator().subjectWithNumber(),
                  alias.toUpperCase(Locale.ROOT),
                  faker.color().hex(),
                  alias,
                  faker.lorem().sentence()),
              slug);
        }
      }
    }
  }
}
