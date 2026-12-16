package in.instello.module.program;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.common.responses.PageResponse;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.program.dto.CreateProgramRequest;
import in.instello.module.program.dto.ProgramAliasAvailabilityRequest;
import in.instello.module.program.dto.ProgramResponse;
import in.instello.module.program.dto.UpdateProgramAliasRequest;
import in.instello.module.program.dto.UpdateProgramNameRequest;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class ProgramServiceTest {

  private static final String INSTITUTION_ID = "inst-1";
  private static final Instant TIME = Instant.parse("2026-01-01T00:00:00Z");

  @Mock private InstitutionRepository institutions;
  @Mock private ProgramRepository programs;

  private final Institution institution = Institution.builder().id(INSTITUTION_ID).build();
  private ProgramService service;

  @BeforeEach
  void setUp() {
    service = new ProgramService(institutions, programs);
  }

  // ---------- create ----------

  @Test
  void createSavesAnActiveProgramWithANormalizedAlias() {
    stubInstitution();
    when(programs.existsByInstitutionAndAliasIgnoreCase(institution, "cs-eng")).thenReturn(false);
    when(programs.saveAndFlush(any(Program.class)))
        .thenAnswer(
            call -> {
              Program program = call.getArgument(0);
              program.setId("p1");
              return program;
            });

    var response =
        service.create(
            new CreateProgramRequest("Computer Engineering", " CS-Eng "), INSTITUTION_ID);

    ArgumentCaptor<Program> saved = ArgumentCaptor.forClass(Program.class);
    verify(programs).saveAndFlush(saved.capture());
    assertThat(saved.getValue().getAlias()).isEqualTo("cs-eng");
    assertThat(saved.getValue().getInstitution()).isSameAs(institution);
    assertThat(saved.getValue().isArchive()).isFalse();
    assertThat(response.id()).isEqualTo("p1");
  }

  @Test
  void createWithATakenAliasIsRejectedWithoutSaving() {
    stubInstitution();
    when(programs.existsByInstitutionAndAliasIgnoreCase(institution, "cs")).thenReturn(true);

    assertThatThrownBy(
            () -> service.create(new CreateProgramRequest("Computer", "CS"), INSTITUTION_ID))
        .isInstanceOf(ConflictException.class);

    verify(programs, never()).saveAndFlush(any());
  }

  @Test
  void aliasClaimedBetweenCheckAndSaveIsReportedAsConflict() {
    stubInstitution();
    when(programs.existsByInstitutionAndAliasIgnoreCase(institution, "cs")).thenReturn(false);
    when(programs.saveAndFlush(any(Program.class)))
        .thenThrow(
            new DataIntegrityViolationException(
                "duplicate",
                new ConstraintViolationException(
                    "duplicate",
                    new SQLException("duplicate", "23505"),
                    Program.UNIQUE_PROGRAM_ALIAS)));

    assertThatThrownBy(
            () -> service.create(new CreateProgramRequest("Computer", "cs"), INSTITUTION_ID))
        .isInstanceOf(ConflictException.class);
  }

  @Test
  void unknownInstitutionIsNotFoundAndNothingIsTouched() {
    when(institutions.findByIdentifier("missing")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.create(new CreateProgramRequest("Computer", "cs"), "missing"))
        .isInstanceOf(ResourceNotFoundException.class);

    verifyNoInteractions(programs);
  }

  // ---------- alias availability ----------

  @Test
  void aliasCheckNormalizesTheAliasAndReportsAvailability() {
    stubInstitution();
    when(programs.existsByInstitutionAndAliasIgnoreCase(institution, "cs")).thenReturn(true);
    when(programs.existsByInstitutionAndAliasIgnoreCase(institution, "new")).thenReturn(false);

    assertThat(
            service
                .checkAlias(INSTITUTION_ID, new ProgramAliasAvailabilityRequest(" CS "))
                .available())
        .isFalse();
    assertThat(
            service
                .checkAlias(INSTITUTION_ID, new ProgramAliasAvailabilityRequest("new"))
                .available())
        .isTrue();
  }

  // ---------- show ----------

  @Test
  void showResolvesTheProgramWithinThePathInstitution() {
    stubInstitution();
    stubProgram("cs", program(false));

    assertThat(service.show(INSTITUTION_ID, "cs").id()).isEqualTo("p1");
    verify(programs).findByIdentifierInInstitution("cs", institution);
  }

  @Test
  void showOfAProgramOutsideThePathInstitutionIsNotFound() {
    stubInstitution();
    when(programs.findByIdentifierInInstitution("other", institution)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.show(INSTITUTION_ID, "other"))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  // ---------- update name / alias ----------

  @Test
  void nameUpdateTrimsTheNameAndKeepsAliasAndArchiveState() {
    stubInstitution();
    Program program = stubProgram("cs", program(true));

    var response =
        service.update(new UpdateProgramNameRequest(" Computer Science "), INSTITUTION_ID, "cs");

    verify(programs).saveAndFlush(program);
    assertThat(response.name()).isEqualTo("Computer Science");
    assertThat(response.alias()).isEqualTo("cs");
    assertThat(response.archived()).isTrue();
  }

  @Test
  void aliasUpdateChangesOnlyTheAliasWhenAvailable() {
    stubInstitution();
    Program program = stubProgram("cs", program(false));
    when(programs.existsByInstitutionAndAliasIgnoreCase(institution, "new-cs")).thenReturn(false);

    var response =
        service.updateAlias(new UpdateProgramAliasRequest("New-CS"), INSTITUTION_ID, "cs");

    verify(programs).saveAndFlush(program);
    assertThat(response.alias()).isEqualTo("new-cs");
    assertThat(response.name()).isEqualTo("Computer Engineering");
    assertThat(response.archived()).isFalse();
  }

  @Test
  void aliasUpdateToATakenAliasIsRejectedWithoutChanges() {
    stubInstitution();
    Program program = stubProgram("cs", program(false));
    when(programs.existsByInstitutionAndAliasIgnoreCase(institution, "me")).thenReturn(true);

    assertThatThrownBy(
            () -> service.updateAlias(new UpdateProgramAliasRequest("me"), INSTITUTION_ID, "cs"))
        .isInstanceOf(ConflictException.class);

    verify(programs, never()).saveAndFlush(any());
    assertThat(program.getAlias()).isEqualTo("cs");
  }

  @Test
  void aliasUpdateToTheProgramsOwnAliasSkipsTheAvailabilityCheck() {
    stubInstitution();
    stubProgram("cs", program(false));

    service.updateAlias(new UpdateProgramAliasRequest("CS"), INSTITUTION_ID, "cs");

    verify(programs, never()).existsByInstitutionAndAliasIgnoreCase(any(), any());
  }

  // ---------- archive / unarchive ----------

  @Test
  void archiveAndUnarchiveFlipTheStateAndRejectRepeats() {
    stubInstitution();
    Program program = stubProgram("cs", program(false));

    assertThat(service.archive(INSTITUTION_ID, "cs").archive()).isTrue();
    assertThatThrownBy(() -> service.archive(INSTITUTION_ID, "cs"))
        .isInstanceOf(BadRequestException.class);

    assertThat(service.unarchive(INSTITUTION_ID, "cs").archive()).isFalse();
    assertThatThrownBy(() -> service.unarchive(INSTITUTION_ID, "cs"))
        .isInstanceOf(BadRequestException.class);

    verify(programs, times(2)).save(program);
    assertThat(program.getName()).isEqualTo("Computer Engineering");
  }

  // ---------- list ----------

  @Test
  void listMapsResultsAndPaginationMetadata() {
    stubInstitution();
    List<Program> content = List.of(program(true));
    when(programs.findAll(ArgumentMatchers.<Specification<Program>>any(), any(Pageable.class)))
        .thenAnswer(call -> new PageImpl<>(content, call.getArgument(1), content.size()));

    PageResponse<ProgramResponse> response =
        service.listByScope(INSTITUTION_ID, true, "cs", PageRequest.of(0, 20));

    assertThat(response.content()).extracting(ProgramResponse::alias).containsExactly("cs");
    assertThat(response.page()).isZero();
    assertThat(response.size()).isEqualTo(20);
    assertThat(response.totalElements()).isEqualTo(1);
  }

  // ---------- helpers ----------

  private void stubInstitution() {
    when(institutions.findByIdentifier(INSTITUTION_ID)).thenReturn(Optional.of(institution));
  }

  private Program stubProgram(String identifier, Program program) {
    when(programs.findByIdentifierInInstitution(identifier, institution))
        .thenReturn(Optional.of(program));
    return program;
  }

  private Program program(boolean archived) {
    return Program.builder()
        .id("p1")
        .institution(institution)
        .name("Computer Engineering")
        .alias("cs")
        .archive(archived)
        .createdAt(TIME)
        .updatedAt(TIME)
        .build();
  }
}
