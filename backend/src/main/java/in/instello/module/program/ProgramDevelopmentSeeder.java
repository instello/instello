package in.instello.module.program;

import in.instello.bootstrap.DevelopmentFoundationSeeder;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.program.dto.CreateProgramRequest;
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

@Component
@Profile("dev & !prod & !production")
@Order(100)
@RequiredArgsConstructor
public class ProgramDevelopmentSeeder implements ApplicationRunner {

  public static final String FIRST_PROGRAM = "demo-program-1";
  public static final String SECOND_PROGRAM = "demo-program-2";

  private final InstitutionRepository institutions;
  private final ProgramRepository programs;
  private final ProgramService programService;

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    Faker faker = new Faker(Locale.forLanguageTag("en-IN"));
    for (String slug : DevelopmentFoundationSeeder.institutionSlugs()) {
      var institution =
          institutions
              .findByIdOrSlug(slug, slug)
              .orElseThrow(
                  () ->
                      new IllegalStateException("Development institution was not seeded: " + slug));
      for (String alias : List.of(FIRST_PROGRAM, SECOND_PROGRAM)) {
        if (programs.findByIdOrAliasAndInstitution(alias, alias, institution).isEmpty()) {
          programService.create(new CreateProgramRequest(faker.educator().course(), alias), slug);
        }
      }
    }
  }
}
