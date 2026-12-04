package in.instello.module.programSubject;

import in.instello.bootstrap.DevelopmentFoundationSeeder;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.program.ProgramDevelopmentSeeder;
import in.instello.module.programSubject.dto.AddProgramSubjectRequest;
import in.instello.module.programSubject.repository.ProgramSubjectRepository;
import in.instello.module.programSubject.service.ProgramSubjectService;
import in.instello.module.programSubject.service.SubjectTypeService;
import in.instello.module.subjectCatalog.SubjectCatalogDevelopmentSeeder;
import in.instello.module.subjectCatalog.SubjectCatalogService;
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
@Order(200)
@RequiredArgsConstructor
public class ProgramSubjectDevelopmentSeeder implements ApplicationRunner {

  private final InstitutionRepository institutions;
  private final SubjectCatalogService catalog;
  private final SubjectTypeService types;
  private final ProgramSubjectRepository allocations;
  private final ProgramSubjectService programSubjects;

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
      seed(institution, ProgramDevelopmentSeeder.FIRST_PROGRAM, 1, "s1", "theory", false, faker);
      seed(institution, ProgramDevelopmentSeeder.FIRST_PROGRAM, 1, "s1", "practical", false, faker);
      seed(institution, ProgramDevelopmentSeeder.SECOND_PROGRAM, 2, "s2", "theory", false, faker);
      seed(institution, ProgramDevelopmentSeeder.SECOND_PROGRAM, 2, "s2", "practical", true, faker);
    }
  }

  private void seed(
      Institution institution,
      String programAlias,
      int subjectNumber,
      String stageAlias,
      String typeName,
      boolean archived,
      Faker faker) {
    String slug = institution.getSlug();
    var subject =
        catalog.findOrThrow(
            slug, SubjectCatalogDevelopmentSeeder.subjectAlias(slug, subjectNumber));
    var type = types.findOrThrow(institution, typeName);
    if (allocations.existsBySubjectAndSubjectType(subject, type)) {
      return;
    }

    var created =
        programSubjects.add(
            new AddProgramSubjectRequest(subject.getId(), type.getId(), faker.lorem().sentence()),
            slug,
            programAlias,
            stageAlias);
    if (archived) {
      programSubjects.archive(slug, created.id());
    }
  }
}
