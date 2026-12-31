package in.instello.module.fee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ForbiddenException;
import in.instello.module.fee.dto.FeeTypes.CreateFeeTypeRequest;
import in.instello.module.fee.dto.FeeTypes.UpdateFeeTypeRequest;
import in.instello.module.fee.entity.FeeType;
import in.instello.module.fee.entity.FeeType.Status;
import in.instello.module.fee.repository.FeeTypeRepository;
import in.instello.module.fee.service.FeeTypeService;
import in.instello.module.institution.InstitutionService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionMemberRepository;
import in.instello.module.user.entity.User;
import in.instello.module.user.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FeeTypeServiceTest {

  private static final String ACTOR_EMAIL = "staff@example.edu";

  @Mock private InstitutionService institutionService;
  @Mock private FeeTypeRepository feeTypeRepository;
  @Mock private UserRepository userRepository;
  @Mock private InstitutionMemberRepository institutionMemberRepository;

  private FeeTypeService service;
  private Institution institution;
  private User actor;

  @BeforeEach
  void setUp() {
    service =
        new FeeTypeService(
            institutionService, feeTypeRepository, userRepository, institutionMemberRepository);
    institution = Institution.builder().id("institution-id").name("KSDC").slug("ksdc").build();
    actor = User.builder().id("staff-id").email(ACTOR_EMAIL).build();
    lenient().when(institutionService.findOrThrow("ksdc")).thenReturn(institution);
  }

  @Test
  void createTrimsNameAndPersistsAnActiveFeeType() {
    givenActorIsInstitutionMember();
    when(feeTypeRepository.existsByInstitutionAndNameIgnoreCaseAndStatus(
            institution, "Laboratory Fee", Status.ACTIVE))
        .thenReturn(false);
    when(feeTypeRepository.saveAndFlush(any(FeeType.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    var response =
        service.create(
            "ksdc", new CreateFeeTypeRequest(" Laboratory Fee ", null, null), ACTOR_EMAIL);

    assertThat(response.name()).isEqualTo("Laboratory Fee");
    assertThat(response.status()).isEqualTo(Status.ACTIVE);
    assertThat(response.createdAt()).isNotNull();
    assertThat(response.isSystem()).isFalse();
    verify(feeTypeRepository).saveAndFlush(any(FeeType.class));
  }

  @Test
  void createRejectsCaseInsensitiveDuplicateActiveName() {
    givenActorIsInstitutionMember();
    when(feeTypeRepository.existsByInstitutionAndNameIgnoreCaseAndStatus(
            institution, "Annual Tuition", Status.ACTIVE))
        .thenReturn(true);

    assertThatThrownBy(
            () ->
                service.create(
                    "ksdc", new CreateFeeTypeRequest("Annual Tuition", null, null), ACTOR_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("already uses this name");
    verify(feeTypeRepository, never()).saveAndFlush(any());
  }

  @Test
  void createReactivatesTombstonedFeeTypeAndRefreshesCreatedAt() {
    givenActorIsInstitutionMember();
    Instant oldCreatedAt = Instant.parse("2025-01-01T00:00:00Z");
    FeeType tombstoned =
        FeeType.builder()
            .id("annual-tuition-id")
            .institution(institution)
            .createdBy(actor)
            .name("Annual Tuition")
            .status(Status.TOMBSTONED)
            .createdAt(oldCreatedAt)
            .tombstonedAt(oldCreatedAt)
            .tombstonedBy(actor)
            .build();
    when(feeTypeRepository.existsByInstitutionAndNameIgnoreCaseAndStatus(
            institution, "Annual Tuition", Status.ACTIVE))
        .thenReturn(false);
    when(feeTypeRepository.findFirstByInstitutionAndNameIgnoreCaseAndStatusOrderByTombstonedAtDesc(
            institution, "Annual Tuition", Status.TOMBSTONED))
        .thenReturn(Optional.of(tombstoned));
    when(feeTypeRepository.saveAndFlush(tombstoned)).thenReturn(tombstoned);

    var response =
        service.create("ksdc", new CreateFeeTypeRequest("Annual Tuition", null, null), ACTOR_EMAIL);

    assertThat(response.id()).isEqualTo("annual-tuition-id");
    assertThat(response.status()).isEqualTo(Status.ACTIVE);
    assertThat(response.createdAt()).isAfter(oldCreatedAt);
    assertThat(response.tombstonedAt()).isNull();
    assertThat(response.tombstonedBy()).isNull();
    assertThat(tombstoned.getCreatedBy()).isSameAs(actor);
    verify(feeTypeRepository).saveAndFlush(tombstoned);
  }

  @Test
  void createRejectsClientSuppliedSystemFields() {
    assertThatThrownBy(
            () ->
                service.create(
                    "ksdc", new CreateFeeTypeRequest("System type", true, "SYSTEM"), ACTOR_EMAIL))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("System fields");
    verify(feeTypeRepository, never()).saveAndFlush(any());
  }

  @Test
  void updateResolvesFeeTypeByKeyAndChangesName() {
    FeeType feeType = feeType("annual-tuition-id", "Annual Tuition", Status.ACTIVE);
    when(feeTypeRepository.findByInstitutionAndIdentifier(institution, "annual-tuition"))
        .thenReturn(List.of(feeType));
    when(feeTypeRepository.existsByInstitutionAndNameIgnoreCaseAndStatusAndIdNot(
            institution, "Annual Tuition Revised", Status.ACTIVE, "annual-tuition-id"))
        .thenReturn(false);
    when(feeTypeRepository.saveAndFlush(feeType)).thenReturn(feeType);

    var response =
        service.update(
            "ksdc",
            "annual-tuition",
            new UpdateFeeTypeRequest("Annual Tuition Revised", null, null));

    assertThat(response.name()).isEqualTo("Annual Tuition Revised");
    verify(feeTypeRepository).findByInstitutionAndIdentifier(institution, "annual-tuition");
  }

  @Test
  void updateRejectsActiveDuplicateName() {
    FeeType feeType = feeType("annual-tuition-id", "Annual Tuition", Status.ACTIVE);
    when(feeTypeRepository.findByInstitutionAndIdentifier(institution, "annual-tuition-id"))
        .thenReturn(List.of(feeType));
    when(feeTypeRepository.existsByInstitutionAndNameIgnoreCaseAndStatusAndIdNot(
            institution, "Other Fee", Status.ACTIVE, "annual-tuition-id"))
        .thenReturn(true);

    assertThatThrownBy(
            () ->
                service.update(
                    "ksdc", "annual-tuition-id", new UpdateFeeTypeRequest("Other Fee", null, null)))
        .isInstanceOf(ConflictException.class);
    verify(feeTypeRepository, never()).saveAndFlush(any());
  }

  @Test
  void deleteTombstonesFeeTypeWithTimestampAndActor() {
    FeeType feeType = feeType("lab-fee-id", "Laboratory Fee", Status.ACTIVE);
    when(feeTypeRepository.findByInstitutionAndIdentifier(institution, "lab-fee-id"))
        .thenReturn(List.of(feeType));
    givenActorIsInstitutionMember();
    when(feeTypeRepository.saveAndFlush(feeType)).thenReturn(feeType);

    var response = service.delete("ksdc", "lab-fee-id", ACTOR_EMAIL);

    assertThat(response.status()).isEqualTo(Status.TOMBSTONED);
    assertThat(response.tombstonedAt()).isNotNull();
    assertThat(response.tombstonedBy()).isEqualTo("staff-id");
  }

  @Test
  void deleteRejectsActorOutsideInstitution() {
    FeeType feeType = feeType("lab-fee-id", "Laboratory Fee", Status.ACTIVE);
    when(feeTypeRepository.findByInstitutionAndIdentifier(institution, "lab-fee-id"))
        .thenReturn(List.of(feeType));
    when(userRepository.findByEmailIgnoreCase(ACTOR_EMAIL)).thenReturn(Optional.of(actor));
    when(institutionMemberRepository.existsByUser_IdAndInstitution_Id("staff-id", "institution-id"))
        .thenReturn(false);

    assertThatThrownBy(() -> service.delete("ksdc", "lab-fee-id", ACTOR_EMAIL))
        .isInstanceOf(ForbiddenException.class);
    verify(feeTypeRepository, never()).saveAndFlush(any());
  }

  private FeeType feeType(String id, String name, Status status) {
    return FeeType.builder()
        .id(id)
        .institution(institution)
        .createdBy(actor)
        .name(name)
        .key(name.toLowerCase().replace(' ', '-'))
        .status(status)
        .createdAt(Instant.parse("2025-01-01T00:00:00Z"))
        .build();
  }

  private void givenActorIsInstitutionMember() {
    when(userRepository.findByEmailIgnoreCase(ACTOR_EMAIL)).thenReturn(Optional.of(actor));
    when(institutionMemberRepository.existsByUser_IdAndInstitution_Id("staff-id", "institution-id"))
        .thenReturn(true);
  }
}
