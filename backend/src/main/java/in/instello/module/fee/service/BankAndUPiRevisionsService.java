package in.instello.module.fee.service;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.fee.dto.BankAndUPiRevisions.BankAndUPiRevisionsResponse.Revision;
import in.instello.module.fee.dto.BankAndUPiRevisions.BankAndUPiRevisionsResponse.RevisionListResponse;
import in.instello.module.fee.entity.BankAndUPiRevisions;
import in.instello.module.fee.entity.BankAndUPiRevisions.Action;
import in.instello.module.fee.entity.BankAndUPiRevisions.ResourceType;
import in.instello.module.fee.repository.BankAndUPiRevisionsRepository;
import in.instello.module.institution.InstitutionService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.user.entity.User;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BankAndUPiRevisionsService {

  private static final int MAX_PAGE_SIZE = 100;

  private final InstitutionService institutionService;
  private final BankAndUPiRevisionsRepository revisionsRepository;

  public BankAndUPiRevisionsService(
      InstitutionService institutionService, BankAndUPiRevisionsRepository revisionsRepository) {
    this.institutionService = institutionService;
    this.revisionsRepository = revisionsRepository;
  }

  @Transactional(readOnly = true)
  public RevisionListResponse list(
      String institutionIdentifier,
      @Nullable ResourceType resourceType,
      @Nullable String resourceId,
      @Nullable String actorId,
      int page,
      int size) {
    validatePagination(page, size);
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    Page<BankAndUPiRevisions> revisions =
        revisionsRepository.search(
            institution,
            resourceType,
            stripOptional(resourceId),
            stripOptional(actorId),
            PageRequest.of(page, size));
    return new RevisionListResponse(
        revisions.getContent().stream().map(BankAndUPiRevisionsService::toResponse).toList(),
        page,
        size,
        revisions.getTotalElements(),
        revisions.getTotalPages());
  }

  @Transactional(readOnly = true)
  public Revision get(String institutionIdentifier, String revisionIdentifier) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    BankAndUPiRevisions revision =
        revisionsRepository
            .findById(revisionIdentifier.strip())
            .orElseThrow(() -> new ResourceNotFoundException("Revision not found"));
    if (!revision.getInstitution().getId().equals(institution.getId())) {
      throw new ResourceNotFoundException("Revision not found");
    }
    return toResponse(revision);
  }

  @Transactional
  public BankAndUPiRevisions record(
      Institution institution,
      ResourceType resourceType,
      String resourceId,
      Action action,
      User actor,
      Map<String, Object> beforeValues,
      Map<String, Object> afterValues) {
    Map<String, Object> changedBefore = new LinkedHashMap<>();
    Map<String, Object> changedAfter = new LinkedHashMap<>();
    Set<String> keys = new LinkedHashSet<>(beforeValues.keySet());
    keys.addAll(afterValues.keySet());
    for (String key : keys) {
      boolean hadBefore = beforeValues.containsKey(key);
      boolean hasAfter = afterValues.containsKey(key);
      Object oldValue = beforeValues.get(key);
      Object newValue = afterValues.get(key);
      if (hadBefore != hasAfter || !Objects.equals(oldValue, newValue)) {
        if (hadBefore) {
          changedBefore.put(key, oldValue);
        }
        if (hasAfter) {
          changedAfter.put(key, newValue);
        }
      }
    }

    BankAndUPiRevisions revision =
        BankAndUPiRevisions.builder()
            .institution(institution)
            .resourceType(resourceType)
            .resourceId(resourceId)
            .action(action)
            .actor(actor)
            .beforeValues(changedBefore)
            .afterValues(changedAfter)
            .build();
    return revisionsRepository.saveAndFlush(revision);
  }

  private static Revision toResponse(BankAndUPiRevisions revision) {
    return new Revision(
        revision.getId(),
        revision.getResourceType(),
        revision.getResourceId(),
        revision.getAction(),
        revision.getActor().getId(),
        revision.getBeforeValues(),
        revision.getAfterValues(),
        revision.getOccurredAt());
  }

  private static @Nullable String stripOptional(@Nullable String value) {
    return value == null || value.isBlank() ? null : value.strip();
  }

  private static void validatePagination(int page, int size) {
    if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
      throw new BadRequestException(
          "Pagination must use a non-negative page and size from 1 to 100");
    }
  }
}
