package in.instello.module.academicPattern.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import in.instello.common.exceptions.BadRequestException;
import in.instello.module.academicPattern.entity.AcademicStage;
import in.instello.module.academicPattern.repository.AcademicStageRepository;
import in.instello.module.institution.entity.Institution;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AcademicStageServiceTest {

  private final AcademicStageRepository repository = mock(AcademicStageRepository.class);
  private final AcademicStageService service = new AcademicStageService(repository);
  private final Institution institution = Institution.builder().build();

  @Test
  void stripsSurroundingWhitespaceBeforeLookup() {
    AcademicStage stage = AcademicStage.builder().build();
    when(repository.findByIdOrAliasInInstitution(institution, "s1")).thenReturn(Optional.of(stage));

    assertThat(service.getInInstitutionOrThrow(institution, "  s1  ")).isSameAs(stage);
  }

  @Test
  void rejectsBlankIdentifierBeforeLookup() {
    assertThatThrownBy(() -> service.getInInstitutionOrThrow(institution, "  "))
        .isInstanceOf(BadRequestException.class);
    verifyNoInteractions(repository);
  }
}
