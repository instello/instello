package in.instello.module.applicationForm.service;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.applicationForm.ApplicationFormRepository;
import in.instello.module.applicationForm.FieldGroupRepository;
import in.instello.module.applicationForm.dto.ApplicationFormFieldGroupResponse;
import in.instello.module.applicationForm.dto.ApplicationFormFieldListResponse;
import in.instello.module.applicationForm.dto.ApplicationFormFieldListResponse.StatusFilter;
import in.instello.module.applicationForm.dto.ApplicationFormFieldOrderResponse;
import in.instello.module.applicationForm.dto.ApplicationFormFieldResponse;
import in.instello.module.applicationForm.dto.CreateApplicationFormFieldRequest;
import in.instello.module.applicationForm.dto.ReorderApplicationFormFieldsRequest;
import in.instello.module.applicationForm.dto.UpdateApplicationFormFieldRequest;
import in.instello.module.applicationForm.entity.ApplicationForm;
import in.instello.module.applicationForm.entity.ApplicationForm.FieldType;
import in.instello.module.applicationForm.entity.ApplicationForm.Status;
import in.instello.module.applicationForm.entity.FieldGroup;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationFormService {
  private static final String DUPLICATE_NAME = "An active field already uses this name";
  private static final String DUPLICATE_KEY = "An application form field already uses this key";

  private static final String DUPLICATE_DISPLAY_ORDER =
      "A field in this group already uses this display order";

  private final InstitutionRepository institutionRepository;
  private final FieldGroupRepository fieldGroupRepository;
  private final ApplicationFormRepository applicationFormRepository;

  public ApplicationFormService(
      InstitutionRepository institutionRepository,
      FieldGroupRepository fieldGroupRepository,
      ApplicationFormRepository applicationFormRepository) {
    this.institutionRepository = institutionRepository;
    this.fieldGroupRepository = fieldGroupRepository;
    this.applicationFormRepository = applicationFormRepository;
  }

  @Transactional
  public ApplicationFormFieldResponse create(
      String institutionIdentifier,
      String groupIdentifier,
      CreateApplicationFormFieldRequest request) {
    Institution institution = findInstitution(institutionIdentifier);
    FieldGroup group = findActiveGroup(institution, groupIdentifier);
    String name = request.name().strip();
    if (applicationFormRepository.existsByInstitutionAndNameIgnoreCaseAndStatus(
        institution, name, Status.ACTIVE)) {
      throw new ConflictException(DUPLICATE_NAME);
    }

    if (applicationFormRepository.existsByFieldGroupAndDisplayOrder(
        group, request.displayOrder())) {
      throw new ConflictException(DUPLICATE_DISPLAY_ORDER);
    }

    List<String> options = request.options();
    ApplicationForm field =
        ApplicationForm.builder()
            .institution(institution)
            .fieldGroup(group)
            .key(availableKey(institution, name))
            .name(name)
            .fieldType(request.type())
            .options(normalizeOptions(request.type(), options == null ? List.of() : options))
            .required(request.required())
            .displayOrder(request.displayOrder())
            .build();
    field = save(field);
    return new ApplicationFormFieldResponse(
        field.getId(),
        field.getKey(),
        field.getFieldGroup().getId(),
        field.getName(),
        field.getFieldType(),
        field.isRequired(),
        field.getStatus(),
        field.getDisplayOrder(),
        List.copyOf(field.getOptions()));
  }

  @Transactional(readOnly = true)
  public ApplicationFormFieldListResponse list(
      String institutionIdentifier, String groupIdentifier, StatusFilter status) {
    Institution institution = findInstitution(institutionIdentifier);
    FieldGroup selectedGroup = findGroup(institution, groupIdentifier);
    List<Status> statuses =
        switch (status) {
          case ACTIVE -> List.of(Status.ACTIVE);
          case TOMBSTONE -> List.of(Status.TOMBSTONE);
          case ALL -> List.of(Status.ACTIVE, Status.TOMBSTONE);
        };

    Map<FieldGroup, List<ApplicationFormFieldResponse>> fieldsByGroup = new LinkedHashMap<>();
    for (ApplicationForm field :
        applicationFormRepository.listByGroup(institution, selectedGroup, statuses)) {
      FieldGroup group = field.getFieldGroup();
      if (status == StatusFilter.ACTIVE && group.getStatus() != FieldGroup.Status.ACTIVE) {
        continue;
      }
      fieldsByGroup
          .computeIfAbsent(group, ignored -> new ArrayList<>())
          .add(
              new ApplicationFormFieldResponse(
                  field.getId(),
                  field.getKey(),
                  field.getFieldGroup().getId(),
                  field.getName(),
                  field.getFieldType(),
                  field.isRequired(),
                  field.getStatus(),
                  field.getDisplayOrder(),
                  List.copyOf(field.getOptions())));
    }

    return new ApplicationFormFieldListResponse(
        fieldsByGroup.entrySet().stream()
            .map(
                entry -> {
                  FieldGroup group = entry.getKey();
                  return new ApplicationFormFieldGroupResponse(
                      group.getId(),
                      group.getKey(),
                      group.getName(),
                      group.getDisplayOrder(),
                      entry.getValue());
                })
            .toList());
  }

  @Transactional
  public ApplicationFormFieldResponse update(
      String institutionIdentifier,
      String groupIdentifier,
      String fieldIdentifier,
      UpdateApplicationFormFieldRequest request) {
    Institution institution = findInstitution(institutionIdentifier);
    FieldGroup group = findGroup(institution, groupIdentifier);
    ApplicationForm field = findField(institution, group, fieldIdentifier);
    if (field.getStatus() == Status.TOMBSTONE
        || field.getFieldGroup().getStatus() != FieldGroup.Status.ACTIVE) {
      throw new ConflictException("The application form field or its group is tombstoned");
    }
    String requestedName = request.name();
    Boolean required = request.required();
    if (requestedName != null) {
      String name = requestedName.strip();
      if (applicationFormRepository.existsByInstitutionAndNameIgnoreCaseAndStatusAndIdNot(
          institution, name, Status.ACTIVE, field.getId())) {
        throw new ConflictException(DUPLICATE_NAME);
      }
      String key = generateKey(name);
      if (!key.equals(field.getKey())) {
        ApplicationForm owner =
            applicationFormRepository.findByInstitutionAndKey(institution, key).orElse(null);
        if (owner != null && !owner.getId().equals(field.getId())) {
          throw new ConflictException(DUPLICATE_KEY);
        }
        field.setKey(key);
      }
      field.setName(name);
    }
    if (required != null) {
      field.setRequired(required);
    }
    List<String> requestedOptions = request.options();
    if (requestedOptions != null) {
      List<String> options = normalizeOptions(field.getFieldType(), requestedOptions);
      if (!options.equals(field.getOptions())) {
        field.setOptions(options);
      }
    }
    field = save(field);
    return new ApplicationFormFieldResponse(
        field.getId(),
        field.getKey(),
        field.getFieldGroup().getId(),
        field.getName(),
        field.getFieldType(),
        field.isRequired(),
        field.getStatus(),
        field.getDisplayOrder(),
        List.copyOf(field.getOptions()));
  }

  @Transactional
  public List<ApplicationFormFieldOrderResponse> reorder(
      String institutionIdentifier,
      String groupIdentifier,
      ReorderApplicationFormFieldsRequest request) {
    Institution institution = findInstitution(institutionIdentifier);
    FieldGroup group = findActiveGroup(institution, groupIdentifier);
    List<ApplicationForm> groupFields =
        applicationFormRepository.listByGroup(
            institution, group, List.of(Status.ACTIVE, Status.TOMBSTONE));
    Map<String, ApplicationForm> activeFields =
        groupFields.stream()
            .filter(field -> field.getStatus() == Status.ACTIVE)
            .collect(Collectors.toMap(ApplicationForm::getId, Function.identity()));
    Map<String, ApplicationForm> activeFieldsByKey =
        activeFields.values().stream()
            .collect(Collectors.toMap(ApplicationForm::getKey, Function.identity()));
    List<ApplicationForm> requestedFields = new ArrayList<>(request.fieldIds().size());
    Set<String> distinctIds = new HashSet<>();
    String invalidOrder = "Provide each active field in this group exactly once by ID or key";
    for (String identifier : request.fieldIds()) {
      ApplicationForm field = activeFields.get(identifier);
      if (field == null) {
        field = activeFieldsByKey.get(identifier);
      }
      if (field == null || !distinctIds.add(field.getId())) {
        throw new BadRequestException(invalidOrder);
      }
      requestedFields.add(field);
    }
    if (requestedFields.size() != activeFields.size()) {
      throw new BadRequestException(invalidOrder);
    }
    Set<Integer> occupiedPositions = new HashSet<>();
    Set<Integer> tombstonedPositions = new HashSet<>();
    for (ApplicationForm field : groupFields) {
      occupiedPositions.add(field.getDisplayOrder());
      if (field.getStatus() == Status.TOMBSTONE) {
        tombstonedPositions.add(field.getDisplayOrder());
      }
    }

    // Flush temporary positions first so swaps cannot collide with existing positions.
    int temporaryPosition = -1;
    for (ApplicationForm field : activeFields.values()) {
      while (!occupiedPositions.add(temporaryPosition)) {
        temporaryPosition--;
      }
      field.setDisplayOrder(temporaryPosition--);
    }

    List<ApplicationFormFieldOrderResponse> ordered = new ArrayList<>(requestedFields.size());
    try {
      applicationFormRepository.flush();
      int displayOrder = 1;
      for (ApplicationForm field : requestedFields) {
        while (tombstonedPositions.contains(displayOrder)) {
          displayOrder++;
        }
        field.setDisplayOrder(displayOrder);
        ordered.add(
            new ApplicationFormFieldOrderResponse(
                field.getId(), field.getKey(), field.getName(), displayOrder));
        displayOrder++;
      }
      applicationFormRepository.flush();
    } catch (DataIntegrityViolationException exception) {
      throw translateConstraintViolation(exception);
    }
    return ordered;
  }

  @Transactional
  public void delete(String institutionIdentifier, String groupIdentifier, String fieldIdentifier) {
    Institution institution = findInstitution(institutionIdentifier);
    FieldGroup group = findGroup(institution, groupIdentifier);
    ApplicationForm field = findField(institution, group, fieldIdentifier);
    if (field.getStatus() == Status.ACTIVE) {
      field.setStatus(Status.TOMBSTONE);
      field.setTombstonedAt(Instant.now());
      applicationFormRepository.saveAndFlush(field);
    }
  }

  private Institution findInstitution(String identifier) {
    return institutionRepository
        .findByIdentifier(identifier)
        .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));
  }

  private FieldGroup findGroup(Institution institution, String identifier) {
    return fieldGroupRepository.findByIdentifier(institution, identifier).stream()
        .findFirst()
        .orElseThrow(() -> new ResourceNotFoundException("Field group not found"));
  }

  private FieldGroup findActiveGroup(Institution institution, String identifier) {
    FieldGroup group = findGroup(institution, identifier);
    if (group.getStatus() != FieldGroup.Status.ACTIVE) {
      throw new ConflictException("The field group is tombstoned");
    }
    return group;
  }

  private ApplicationForm findField(Institution institution, FieldGroup group, String identifier) {
    return applicationFormRepository.findByIdentifier(institution, group, identifier).stream()
        .findFirst()
        .orElseThrow(() -> new ResourceNotFoundException("Application form field not found"));
  }

  private static List<String> normalizeOptions(FieldType type, List<String> options) {
    boolean selectable = type == FieldType.SINGLE_SELECT || type == FieldType.MULTI_SELECT;
    if (selectable && options.isEmpty()) {
      throw new BadRequestException("Select fields require at least one option");
    }
    if (!selectable && !options.isEmpty()) {
      throw new BadRequestException("Only select fields can have options");
    }

    List<String> normalized = options.stream().map(String::strip).toList();
    if (new HashSet<>(normalized).size() != normalized.size()) {
      throw new BadRequestException("Options must be unique within a field");
    }
    return normalized;
  }

  private String availableKey(Institution institution, String name) {
    String key = generateKey(name);
    ApplicationForm existing =
        applicationFormRepository.findByInstitutionAndKey(institution, key).orElse(null);
    if (existing == null) {
      return key;
    }
    if (existing.getStatus() == Status.ACTIVE) {
      throw new ConflictException(DUPLICATE_KEY);
    }
    for (int sequence = 2; ; sequence++) {
      String suffix = "-" + sequence;
      String candidate = key.substring(0, Math.min(key.length(), 255 - suffix.length())) + suffix;
      if (applicationFormRepository.findByInstitutionAndKey(institution, candidate).isEmpty()) {
        return candidate;
      }
    }
  }

  private static String generateKey(String name) {
    return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
  }

  private ApplicationForm save(ApplicationForm field) {
    try {
      return applicationFormRepository.saveAndFlush(field);
    } catch (DataIntegrityViolationException exception) {
      throw translateConstraintViolation(exception);
    }
  }

  private static RuntimeException translateConstraintViolation(
      DataIntegrityViolationException exception) {
    if (exception.getCause() instanceof ConstraintViolationException violation) {
      String constraint = violation.getConstraintName();
      if ("uk_application_form_institution_key".equals(constraint)) {
        return new ConflictException(DUPLICATE_KEY);
      }
      if ("uk_application_form_group_display_order".equals(constraint)) {
        return new ConflictException(DUPLICATE_DISPLAY_ORDER);
      }
    }
    return exception;
  }
}
