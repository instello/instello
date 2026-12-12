package in.instello.module.subjectCatalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.subjectCatalog.dto.CreateSubjectRequest;
import in.instello.module.subjectCatalog.dto.SubjectAliasAvailabilityRequest;
import in.instello.module.subjectCatalog.dto.UpdateSubjectRequest;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class SubjectCatalogServiceTest {

  private static final String INSTITUTION_ID = "inst-1";

  @Mock private InstitutionRepository institutions;
  @Mock private SubjectRepository subjects;

  private final Institution institution = Institution.builder().id(INSTITUTION_ID).build();
  private SubjectCatalogService service;

  @BeforeEach
  void setUp() {
    service = new SubjectCatalogService(institutions, subjects);
  }

  @Test
  void createSavesAnActiveSubjectUnderThePathInstitution() {
    stubInstitution();
    when(subjects.save(any(Subject.class))).thenAnswer(call -> call.getArgument(0));

    service.create(
        new CreateSubjectRequest("Maths", "MAT101", "#1E88E5", "math", null), INSTITUTION_ID);

    ArgumentCaptor<Subject> saved = ArgumentCaptor.forClass(Subject.class);
    verify(subjects).save(saved.capture());
    assertThat(saved.getValue().getInstitution()).isSameAs(institution);
    assertThat(saved.getValue().isArchive()).isFalse();
  }

  @Test
  void unknownInstitutionIsNotFoundAndNothingIsSaved() {
    when(institutions.findByIdentifier("missing")).thenReturn(Optional.empty());

    assertThatThrownBy(
            () ->
                service.create(
                    new CreateSubjectRequest("Maths", "MAT101", "#1E88E5", "math", null),
                    "missing"))
        .isInstanceOf(ResourceNotFoundException.class);
    verifyNoInteractions(subjects);
  }

  @Test
  void updateAppliesFieldsAndKeepsArchiveState() {
    stubInstitution();
    Subject subject = stubSubject(true);

    var response =
        service.update(
            new UpdateSubjectRequest("Applied Maths", null, null, null), INSTITUTION_ID, "math");

    verify(subjects).save(subject);
    assertThat(response.name()).isEqualTo("Applied Maths");
    assertThat(response.archive()).isTrue();
  }

  @Test
  void archiveAndUnarchiveFlipStateAndRejectRepeats() {
    stubInstitution();
    Subject subject = stubSubject(false);

    assertThat(service.archive(INSTITUTION_ID, "math").archive()).isTrue();
    assertThatThrownBy(() -> service.archive(INSTITUTION_ID, "math"))
        .isInstanceOf(BadRequestException.class);

    assertThat(service.unarchive(INSTITUTION_ID, "math").archive()).isFalse();
    assertThatThrownBy(() -> service.unarchive(INSTITUTION_ID, "math"))
        .isInstanceOf(BadRequestException.class);

    verify(subjects, org.mockito.Mockito.times(2)).save(subject);
  }

  @Test
  void aliasCheckReportsAvailability() {
    stubInstitution();
    stubSubject(false);
    when(subjects.findByIdOrAliasAndInstitution("new", "new", institution))
        .thenReturn(Optional.empty());

    assertThat(
            service
                .checkAlias(INSTITUTION_ID, new SubjectAliasAvailabilityRequest("math"))
                .available())
        .isFalse();
    assertThat(
            service
                .checkAlias(INSTITUTION_ID, new SubjectAliasAvailabilityRequest("new"))
                .available())
        .isTrue();
  }

  @Test
  void listCapsPageSizeAndDropsUnsupportedSortFields() {
    stubInstitution();
    when(subjects.findAll(ArgumentMatchers.<Specification<Subject>>any(), any(Pageable.class)))
        .thenAnswer(call -> new PageImpl<Subject>(List.of(), call.getArgument(1), 0));

    service.list(INSTITUTION_ID, null, PageRequest.of(0, 500, Sort.by("institution")));

    ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
    verify(subjects).findAll(ArgumentMatchers.<Specification<Subject>>any(), pageable.capture());
    assertThat(pageable.getValue())
        .isEqualTo(PageRequest.of(0, 100, Sort.by(Sort.Direction.DESC, "createdAt")));
  }

  private void stubInstitution() {
    when(institutions.findByIdentifier(INSTITUTION_ID)).thenReturn(Optional.of(institution));
  }

  private Subject stubSubject(boolean archived) {
    Subject subject =
        Subject.builder()
            .id("sub-1")
            .institution(institution)
            .name("Maths")
            .code("MAT101")
            .alias("math")
            .colorHash("#1E88E5")
            .archive(archived)
            .build();
    when(subjects.findByIdOrAliasAndInstitution("math", "math", institution))
        .thenReturn(Optional.of(subject));
    return subject;
  }
}
