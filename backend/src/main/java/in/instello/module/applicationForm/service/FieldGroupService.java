package in.instello.module.applicationForm.service;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.applicationForm.FieldGroupRepository;
import in.instello.module.applicationForm.dto.CreateFieldGroupRequest;
import in.instello.module.applicationForm.dto.FieldGroupListResponse;
import in.instello.module.applicationForm.dto.FieldGroupListResponse.StatusFilter;
import in.instello.module.applicationForm.dto.FieldGroupResponse;
import in.instello.module.applicationForm.dto.UpdateFieldGroupDisplayOrderRequest;
import in.instello.module.applicationForm.dto.UpdateFieldGroupNameRequest;
import in.instello.module.applicationForm.dto.UpdateFieldGroupResponse;
import in.instello.module.applicationForm.entity.ApplicationForm;
import in.instello.module.applicationForm.entity.FieldGroup;
import in.instello.module.applicationForm.entity.FieldGroup.Status;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import java.time.Instant;
import java.util.Locale;
import org.hibernate.exception.ConstraintViolationException;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FieldGroupService {

  private static final String DUPLICATE_NAME = "Group name exists already";
  private static final String DUPLICATE_KEY = "Group key exists already";
  private static final String DUPLICATE_DISPLAY_ORDER = "Display order exists already";

  private final InstitutionRepository institutionRepository;
  private final FieldGroupRepository fieldGroupRepository;

  public FieldGroupService(
      InstitutionRepository institutionRepository, FieldGroupRepository fieldGroupRepository) {
    this.institutionRepository = institutionRepository;
    this.fieldGroupRepository = fieldGroupRepository;
  }

  @Transactional
  public FieldGroupResponse create(CreateFieldGroupRequest request, String institutionIdentifier) {
    Institution institution = findInstitution(institutionIdentifier);
    String name = request.name().strip();
    if (fieldGroupRepository.existsByInstitutionAndNameIgnoreCaseAndStatus(
        institution, name, Status.ACTIVE)) {
      throw new ConflictException(DUPLICATE_NAME);
    }

    int displayOrder = request.displayOrder();
    requireAvailableDisplayOrder(institution, displayOrder, null);

    String key = availableKey(institution, name);
    FieldGroup group =
        FieldGroup.builder()
            .institution(institution)
            .key(key)
            .name(name)
            .description(normalizeDescription(request.description()))
            .displayOrder(displayOrder)
            .build();
    return FieldGroupResponse.from(save(group));
  }

  @Transactional(readOnly = true)
  public FieldGroupListResponse list(
      String institutionIdentifier, StatusFilter status, Pageable pageable) {
    Institution institution = findInstitution(institutionIdentifier);
    Page<FieldGroup> page =
        switch (status) {
          case ACTIVE ->
              fieldGroupRepository.findByInstitutionAndStatus(institution, Status.ACTIVE, pageable);
          case TOMBSTONE ->
              fieldGroupRepository.findByInstitutionAndStatus(
                  institution, Status.TOMBSTONE, pageable);
          case ALL -> fieldGroupRepository.findByInstitution(institution, pageable);
        };
    return FieldGroupListResponse.from(page.map(FieldGroupResponse::from));
  }

  @Transactional
  public FieldGroupResponse updateName(
      UpdateFieldGroupNameRequest request, String institutionIdentifier, String groupIdentifier) {
    FieldGroup group = findEditableGroup(institutionIdentifier, groupIdentifier);
    String requestedName = request.name();
    String description = request.description();
    if (requestedName == null && description == null) {
      throw new BadRequestException("Provide a name or description to update");
    }
    if (requestedName != null) {
      String name = requestedName.strip();
      if (fieldGroupRepository.existsByInstitutionAndNameIgnoreCaseAndStatusAndIdNot(
          group.getInstitution(), name, Status.ACTIVE, group.getId())) {
        throw new ConflictException(DUPLICATE_NAME);
      }
      String key = generateKey(name);
      if (!key.equals(group.getKey())) {
        FieldGroup keyOwner =
            fieldGroupRepository.findByInstitutionAndKey(group.getInstitution(), key).orElse(null);
        if (keyOwner != null && !keyOwner.getId().equals(group.getId())) {
          throw new ConflictException(DUPLICATE_KEY);
        }
        group.setKey(key);
      }
      group.setName(name);
    }
    if (description != null) {
      group.setDescription(normalizeDescription(description));
    }
    return FieldGroupResponse.from(save(group));
  }

  @Transactional
  public UpdateFieldGroupResponse updateDisplayOrder(
      UpdateFieldGroupDisplayOrderRequest request,
      String institutionIdentifier,
      String groupIdentifier) {
    FieldGroup group = findEditableGroup(institutionIdentifier, groupIdentifier);
    int displayOrder = request.displayOrder();
    requireAvailableDisplayOrder(group.getInstitution(), displayOrder, group);
    group.setDisplayOrder(displayOrder);
    return UpdateFieldGroupResponse.forDisplayOrder(save(group));
  }

  @Transactional(readOnly = true)
  public FieldGroupResponse get(String institutionIdentifier, String groupIdentifier) {
    FieldGroup group = findGroup(institutionIdentifier, groupIdentifier);
    if (group.getStatus() == Status.TOMBSTONE) {
      throw new ResourceNotFoundException("Field group not found");
    }
    return FieldGroupResponse.from(group);
  }

  @Transactional
  public void delete(String institutionIdentifier, String groupIdentifier) {
    FieldGroup group = findGroup(institutionIdentifier, groupIdentifier);
    if (fieldGroupRepository.hasFieldsOtherThanStatus(group, ApplicationForm.Status.TOMBSTONE)) {
      throw new ConflictException("All linked fields must be tombstoned before deleting the group");
    }
    if (group.getStatus() == Status.TOMBSTONE) {
      return;
    }
    group.setStatus(Status.TOMBSTONE);
    group.setTombstonedAt(Instant.now());
    save(group);
  }

  private FieldGroup findEditableGroup(String institutionIdentifier, String groupIdentifier) {
    FieldGroup group = findGroup(institutionIdentifier, groupIdentifier);
    if (group.getStatus() == Status.TOMBSTONE) {
      throw new ConflictException("The field group is tombstoned");
    }
    return group;
  }

  private FieldGroup findGroup(String institutionIdentifier, String groupIdentifier) {
    Institution institution = findInstitution(institutionIdentifier);
    return fieldGroupRepository.findByIdentifier(institution, groupIdentifier).stream()
        .findFirst()
        .orElseThrow(() -> new ResourceNotFoundException("Field group not found"));
  }

  private void requireAvailableDisplayOrder(
      Institution institution, int displayOrder, @Nullable FieldGroup currentGroup) {
    FieldGroup occupyingOrder =
        fieldGroupRepository
            .findByInstitutionAndDisplayOrder(institution, displayOrder)
            .orElse(null);
    if (occupyingOrder != null
        && (currentGroup == null || !occupyingOrder.getId().equals(currentGroup.getId()))) {
      throw new ConflictException(DUPLICATE_DISPLAY_ORDER);
    }
  }

  private Institution findInstitution(String identifier) {
    return institutionRepository
        .findByIdentifier(identifier)
        .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));
  }

  private String availableKey(Institution institution, String name) {
    String key = generateKey(name);
    FieldGroup existing =
        fieldGroupRepository.findByInstitutionAndKey(institution, key).orElse(null);
    if (existing == null) {
      return key;
    }
    if (existing.getStatus() == Status.ACTIVE) {
      throw new ConflictException(DUPLICATE_KEY);
    }
    // A replacement can reuse the name, while the retired group's key remains reserved.
    for (int sequence = 2; ; sequence++) {
      String suffix = "-" + sequence;
      String candidate = key.substring(0, Math.min(key.length(), 255 - suffix.length())) + suffix;
      if (fieldGroupRepository.findByInstitutionAndKey(institution, candidate).isEmpty()) {
        return candidate;
      }
    }
  }

  private static String generateKey(String name) {
    String key =
        name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    if (key.isEmpty()) {
      throw new BadRequestException("Group name must contain a letter or digit to generate a key");
    }
    return key;
  }

  private static @Nullable String normalizeDescription(@Nullable String description) {
    return description == null || description.isBlank() ? null : description.strip();
  }

  private FieldGroup save(FieldGroup group) {
    try {
      return fieldGroupRepository.saveAndFlush(group);
    } catch (DataIntegrityViolationException exception) {
      if (exception.getCause() instanceof ConstraintViolationException violation) {
        String constraint = violation.getConstraintName();
        if ("uk_application_form_group_institution_name".equals(constraint)) {
          throw new ConflictException(DUPLICATE_NAME);
        }
        if ("uk_application_form_group_institution_key".equals(constraint)) {
          throw new ConflictException(DUPLICATE_KEY);
        }
        if ("uk_application_form_group_institution_display_order".equals(constraint)) {
          throw new ConflictException(DUPLICATE_DISPLAY_ORDER);
        }
      }
      throw exception;
    }
  }
}
