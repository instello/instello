package in.instello.module.programClass;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.academicPattern.entity.AcademicStage;
import in.instello.module.academicPattern.service.AcademicStageService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.program.Program;
import in.instello.module.program.ProgramService;
import in.instello.module.programClass.dto.*;
import java.sql.SQLException;
import java.util.Optional;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;

class ProgramClassServiceTest {

  private final ProgramService programService = mock(ProgramService.class);
  private final AcademicStageService stageService = mock(AcademicStageService.class);
  private final InstitutionRepository institutionRepository = mock(InstitutionRepository.class);
  private final ProgramClassRepository repository = mock(ProgramClassRepository.class);
  private final ProgramClassService service =
      new ProgramClassService(programService, stageService, institutionRepository, repository);

  private final Institution institution = mock(Institution.class);
  private final Program program = mock(Program.class);
  private final AcademicStage stage = mock(AcademicStage.class);

  @BeforeEach
  void stubLookups() {
    when(institutionRepository.findByIdentifier("inst")).thenReturn(Optional.of(institution));
    when(programService.findOrThrow("inst", "prog")).thenReturn(program);
    when(stageService.getInInstitutionOrThrow(eq(institution), any())).thenReturn(stage);
  }

  // ---------- create ----------

  @Test
  void createSavesLowercasedNameAndAliasInProgramWithStage() {
    when(repository.saveAndFlush(any(ProgramClass.class))).thenAnswer(i -> i.getArgument(0));

    CreateProgramClassResponse response =
        service.createProgramClass(createRequest(), "inst", "prog");

    ArgumentCaptor<ProgramClass> captor = ArgumentCaptor.forClass(ProgramClass.class);
    verify(repository).saveAndFlush(captor.capture());
    ProgramClass saved = captor.getValue();
    assertEquals("section a", saved.getName());
    assertEquals("sec-a", saved.getAlias());
    assertEquals(program, saved.getProgram());
    assertEquals(stage, saved.getAcademicStage());
    assertEquals("sec-a", response.alias());
  }

  @Test
  void createFailsWhenNameExists() {
    when(repository.existsByNameInProgramAndInstitution("section a", program, institution))
        .thenReturn(true);

    assertThrows(
        BadRequestException.class,
        () -> service.createProgramClass(createRequest(), "inst", "prog"));
    verify(repository, never()).saveAndFlush(any());
  }

  @Test
  void createFailsWhenAliasExists() {
    when(repository.existsByProgramAndAlias(program, "sec-a")).thenReturn(true);

    assertThrows(
        ConflictException.class, () -> service.createProgramClass(createRequest(), "inst", "prog"));
    verify(repository, never()).saveAndFlush(any());
  }

  @Test
  void createMapsAliasUniqueViolationToConflict() {
    when(repository.saveAndFlush(any(ProgramClass.class))).thenThrow(aliasViolation());

    assertThrows(
        ConflictException.class, () -> service.createProgramClass(createRequest(), "inst", "prog"));
  }

  // ---------- show ----------

  @Test
  void showFailsWhenClassNotInProgram() {
    when(repository.findByIdOrAliasInInstitution("cls", "cls", institution, program))
        .thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.show("inst", "prog", "cls"));
  }

  // ---------- checkAlias ----------

  @Test
  void checkAliasLowercasesAndReportsAvailability() {
    when(repository.existsByProgramAndAlias(program, "sec-a")).thenReturn(false);
    when(repository.existsByProgramAndAlias(program, "sec-b")).thenReturn(true);

    assertTrue(
        service
            .checkAlias("inst", "prog", new ProgramClassAliasAvailabilityRequest("SEC-A"))
            .available());
    assertFalse(
        service
            .checkAlias("inst", "prog", new ProgramClassAliasAvailabilityRequest("sec-b"))
            .available());
  }

  // ---------- update name ----------

  @Test
  void updateNameSavesNewName() {
    ProgramClass existing = givenExistingClass();
    when(repository.save(existing)).thenReturn(existing);

    UpdateProgramClassNameResponse response =
        service.updateName(nameRequest("Section B"), "inst", "prog", "cls");

    assertEquals("section b", response.name());
    assertEquals("sec-a", existing.getAlias());
  }

  @Test
  void updateNameFailsWhenNameTaken() {
    givenExistingClass();
    when(repository.existsByNameInProgramAndInstitution("section b", program, institution))
        .thenReturn(true);

    assertThrows(
        BadRequestException.class,
        () -> service.updateName(nameRequest("Section B"), "inst", "prog", "cls"));
    verify(repository, never()).save(any());
  }

  // ---------- update alias ----------

  @Test
  void updateAliasSavesNewAliasAndKeepsName() {
    ProgramClass existing = givenExistingClass();
    when(repository.saveAndFlush(existing)).thenReturn(existing);

    UpdateProgramClassAliasResponse response =
        service.updateAlias(aliasRequest("SEC-B"), "inst", "prog", "cls");

    assertEquals("sec-b", response.alias());
    assertEquals("section a", existing.getName());
  }

  @Test
  void updateAliasFailsWhenAliasTaken() {
    givenExistingClass();
    when(repository.existsByProgramAndAlias(program, "sec-b")).thenReturn(true);

    assertThrows(
        ConflictException.class,
        () -> service.updateAlias(aliasRequest("sec-b"), "inst", "prog", "cls"));
    verify(repository, never()).saveAndFlush(any());
  }

  @Test
  void updateAliasSkipsCheckWhenAliasUnchanged() {
    ProgramClass existing = givenExistingClass();
    when(repository.saveAndFlush(existing)).thenReturn(existing);

    service.updateAlias(aliasRequest("SEC-A"), "inst", "prog", "cls");

    verify(repository, never()).existsByProgramAndAlias(any(), any());
  }

  // ---------- helpers ----------

  private ProgramClass givenExistingClass() {
    ProgramClass existing = ProgramClass.builder().name("section a").alias("sec-a").build();
    when(repository.findByIdOrAliasInInstitution("cls", "cls", institution, program))
        .thenReturn(Optional.of(existing));
    return existing;
  }

  private DataIntegrityViolationException aliasViolation() {
    return new DataIntegrityViolationException(
        "duplicate",
        new ConstraintViolationException(
            "duplicate", new SQLException(), ProgramClass.UNIQUE_PROGRAM_CLASS_PROGRAM_ALIAS));
  }

  private CreateProgramClassRequest createRequest() {
    return new CreateProgramClassRequest("Section A", "SEC-A", "s1");
  }

  private UpdateProgramClassNameRequest nameRequest(String name) {
    UpdateProgramClassNameRequest request = mock(UpdateProgramClassNameRequest.class);
    when(request.name()).thenReturn(name);
    return request;
  }

  private UpdateProgramClassAliasRequest aliasRequest(String alias) {
    UpdateProgramClassAliasRequest request = mock(UpdateProgramClassAliasRequest.class);
    when(request.alias()).thenReturn(alias);
    return request;
  }
}
