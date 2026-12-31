package in.instello.module.fee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ForbiddenException;
import in.instello.module.fee.dto.FeeCategory.CreateFeeCategoryRequest;
import in.instello.module.fee.dto.FeeCategory.UpdateFeeCategoryRequest;
import in.instello.module.fee.entity.FeeCategory;
import in.instello.module.fee.entity.FeeCategory.Status;
import in.instello.module.fee.entity.FeeCategory.Type;
import in.instello.module.fee.repository.FeeCategoryRepository;
import in.instello.module.fee.service.FeeCategoryService;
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
class FeeCategoryServiceTest {

  private static final String ACTOR_EMAIL = "staff@example.edu";

  @Mock private InstitutionService institutionService;
  @Mock private FeeCategoryRepository feeCategoryRepository;
  @Mock private UserRepository userRepository;
  @Mock private InstitutionMemberRepository institutionMemberRepository;

  private FeeCategoryService service;
  private Institution institution;
  private User actor;

  @BeforeEach
  void setUp() {
    service =
        new FeeCategoryService(
            institutionService, feeCategoryRepository, userRepository, institutionMemberRepository);
    institution = Institution.builder().id("institution-id").name("KSDC").slug("ksdc").build();
    actor = User.builder().id("staff-id").email(ACTOR_EMAIL).build();
    when(institutionService.findOrThrow("ksdc")).thenReturn(institution);
  }

  @Test
  void createTrimsNameAndPersistsAnActiveOrdinaryCategory() {
    givenActorIsInstitutionMember();
    when(feeCategoryRepository.existsByInstitutionAndNameIgnoreCaseAndTypeAndStatus(
            institution, "Accommodation", Type.OTHERS, Status.ACTIVE))
        .thenReturn(false);
    when(feeCategoryRepository.saveAndFlush(any(FeeCategory.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    var response =
        service.create(
            "ksdc",
            new CreateFeeCategoryRequest(" Accommodation ", Type.OTHERS, null, null),
            ACTOR_EMAIL);

    assertThat(response.name()).isEqualTo("Accommodation");
    assertThat(response.type()).isEqualTo(Type.OTHERS);
    assertThat(response.status()).isEqualTo(Status.ACTIVE);
    assertThat(response.isSystem()).isFalse();
    verify(feeCategoryRepository).saveAndFlush(any(FeeCategory.class));
  }

  @Test
  void createRejectsCaseInsensitiveDuplicateActiveNameAndType() {
    givenActorIsInstitutionMember();
    when(feeCategoryRepository.existsByInstitutionAndNameIgnoreCaseAndTypeAndStatus(
            institution, "academic", Type.ACADEMICS, Status.ACTIVE))
        .thenReturn(true);

    assertThatThrownBy(
            () ->
                service.create(
                    "ksdc",
                    new CreateFeeCategoryRequest("academic", Type.ACADEMICS, null, null),
                    ACTOR_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("already uses this name and type");
    verify(feeCategoryRepository, never()).saveAndFlush(any());
  }

  @Test
  void createReactivatesTombstonedCategoryWithSameNameAndType() {
    givenActorIsInstitutionMember();
    Instant oldCreatedAt = Instant.parse("2025-01-01T00:00:00Z");
    FeeCategory tombstoned =
        FeeCategory.builder()
            .id("college-fee-id")
            .institution(institution)
            .createdBy(actor)
            .name("College fee")
            .type(Type.ACADEMICS)
            .status(Status.TOMBSTONED)
            .createdAt(oldCreatedAt)
            .tombstonedAt(oldCreatedAt)
            .tombstonedBy(actor)
            .build();
    when(feeCategoryRepository.existsByInstitutionAndNameIgnoreCaseAndTypeAndStatus(
            institution, "College fee", Type.ACADEMICS, Status.ACTIVE))
        .thenReturn(false);
    when(feeCategoryRepository
            .findFirstByInstitutionAndNameIgnoreCaseAndTypeAndStatusOrderByTombstonedAtDesc(
                institution, "College fee", Type.ACADEMICS, Status.TOMBSTONED))
        .thenReturn(Optional.of(tombstoned));
    when(feeCategoryRepository.saveAndFlush(tombstoned)).thenReturn(tombstoned);

    var response =
        service.create(
            "ksdc",
            new CreateFeeCategoryRequest("College fee", Type.ACADEMICS, null, null),
            ACTOR_EMAIL);

    assertThat(response.id()).isEqualTo("college-fee-id");
    assertThat(response.status()).isEqualTo(Status.ACTIVE);
    assertThat(response.createdAt()).isAfter(oldCreatedAt);
    assertThat(response.tombstonedAt()).isNull();
    assertThat(response.tombstonedBy()).isNull();
    assertThat(tombstoned.getCreatedBy()).isSameAs(actor);
    verify(feeCategoryRepository).saveAndFlush(tombstoned);
  }

  @Test
  void createWithDifferentTypeKeepsTombstonedCategoryAndCreatesAnother() {
    givenActorIsInstitutionMember();
    Instant tombstonedAt = Instant.parse("2025-01-01T00:00:00Z");
    FeeCategory tombstoned =
        FeeCategory.builder()
            .id("college-fee-academics")
            .institution(institution)
            .createdBy(actor)
            .name("College fee")
            .type(Type.ACADEMICS)
            .status(Status.TOMBSTONED)
            .createdAt(tombstonedAt)
            .tombstonedAt(tombstonedAt)
            .build();
    when(feeCategoryRepository.existsByInstitutionAndNameIgnoreCaseAndTypeAndStatus(
            institution, "College fee", Type.OTHERS, Status.ACTIVE))
        .thenReturn(false);
    when(feeCategoryRepository
            .findFirstByInstitutionAndNameIgnoreCaseAndTypeAndStatusOrderByTombstonedAtDesc(
                institution, "College fee", Type.OTHERS, Status.TOMBSTONED))
        .thenReturn(Optional.empty());
    when(feeCategoryRepository.saveAndFlush(any(FeeCategory.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    var response =
        service.create(
            "ksdc",
            new CreateFeeCategoryRequest("College fee", Type.OTHERS, null, null),
            ACTOR_EMAIL);

    assertThat(response.id()).isNotEqualTo("college-fee-academics");
    assertThat(response.type()).isEqualTo(Type.OTHERS);
    assertThat(response.status()).isEqualTo(Status.ACTIVE);
    assertThat(tombstoned.getStatus()).isEqualTo(Status.TOMBSTONED);
    assertThat(tombstoned.getTombstonedAt()).isEqualTo(tombstonedAt);
    verify(feeCategoryRepository).saveAndFlush(any(FeeCategory.class));
  }

  @Test
  void updateResolvesCategoryByKeyAndUpdatesProvidedFields() {
    FeeCategory category = category("college-fee-id", "College fee", Type.ACADEMICS, Status.ACTIVE);
    when(feeCategoryRepository.findAllByInstitutionAndIdentifier(institution, "college-fee"))
        .thenReturn(List.of(category));
    when(feeCategoryRepository.existsByInstitutionAndNameIgnoreCaseAndTypeAndStatusAndIdNot(
            institution, "College fee updated", Type.OTHERS, Status.ACTIVE, "college-fee-id"))
        .thenReturn(false);
    when(feeCategoryRepository.saveAndFlush(category)).thenReturn(category);

    var response =
        service.update(
            "ksdc",
            "college-fee",
            new UpdateFeeCategoryRequest("College fee updated", Type.OTHERS, null, null));

    assertThat(response.name()).isEqualTo("College fee updated");
    assertThat(response.type()).isEqualTo(Type.OTHERS);
    verify(feeCategoryRepository).findAllByInstitutionAndIdentifier(institution, "college-fee");
  }

  @Test
  void updateRejectsSystemManagedCategory() {
    FeeCategory builtIn =
        category("settlement-id", "Settlement Fees", Type.ACADEMICS, Status.ACTIVE);
    builtIn.setSystem(true);
    when(feeCategoryRepository.findAllByInstitutionAndIdentifier(institution, "settlement-id"))
        .thenReturn(List.of(builtIn));

    assertThatThrownBy(
            () ->
                service.update(
                    "ksdc",
                    "settlement-id",
                    new UpdateFeeCategoryRequest("Changed", null, null, null)))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("System fee categories");
    verify(feeCategoryRepository, never()).saveAndFlush(any());
  }

  @Test
  void deleteTombstonesCategoryWithTimestampAndActor() {
    FeeCategory category = category("sports-id", "Sports", Type.ACADEMICS, Status.ACTIVE);
    when(feeCategoryRepository.findAllByInstitutionAndIdentifier(institution, "sports-id"))
        .thenReturn(List.of(category));
    givenActorIsInstitutionMember();
    when(feeCategoryRepository.saveAndFlush(category)).thenReturn(category);

    var response = service.delete("ksdc", "sports-id", ACTOR_EMAIL);

    assertThat(response.status()).isEqualTo(Status.TOMBSTONED);
    assertThat(response.tombstonedAt()).isNotNull();
    assertThat(category.getTombstonedBy()).isSameAs(actor);
  }

  @Test
  void deleteRejectsActorOutsideInstitution() {
    FeeCategory category = category("sports-id", "Sports", Type.ACADEMICS, Status.ACTIVE);
    when(feeCategoryRepository.findAllByInstitutionAndIdentifier(institution, "sports-id"))
        .thenReturn(List.of(category));
    when(userRepository.findByEmailIgnoreCase(ACTOR_EMAIL)).thenReturn(Optional.of(actor));
    when(institutionMemberRepository.existsByUser_IdAndInstitution_Id("staff-id", "institution-id"))
        .thenReturn(false);

    assertThatThrownBy(() -> service.delete("ksdc", "sports-id", ACTOR_EMAIL))
        .isInstanceOf(ForbiddenException.class);
    verify(feeCategoryRepository, never()).saveAndFlush(any());
  }

  private FeeCategory category(String id, String name, Type type, Status status) {
    return FeeCategory.builder()
        .id(id)
        .institution(institution)
        .createdBy(actor)
        .name(name)
        .key(name.toLowerCase().replace(' ', '-'))
        .type(type)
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
