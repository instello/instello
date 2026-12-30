package in.instello.module.admission.service;

import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.admission.dto.casteCategory.CasteListResponse;
import in.instello.module.admission.dto.casteCategory.CasteListResponse.StatusFilter;
import in.instello.module.admission.dto.casteCategory.CasteResponse;
import in.instello.module.admission.dto.casteCategory.CreateCasteRequest;
import in.instello.module.admission.dto.casteCategory.UpdateCasteRequest;
import in.instello.module.admission.entity.AdmissionCasteCategory;
import in.instello.module.admission.entity.AdmissionCasteCategory.Status;
import in.instello.module.admission.repository.AdmissionCasteCategoryRepository;
import java.util.List;
import org.hibernate.exception.ConstraintViolationException;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdmissionCasteCategoryService {
  private static final String DUPLICATE_CASTE = "A caste name exists already";

  private final AdmissionCasteCategoryRepository repository;

  public AdmissionCasteCategoryService(AdmissionCasteCategoryRepository repository) {
    this.repository = repository;
  }

  @Transactional
  public CasteResponse create(CreateCasteRequest request) {
    String category = request.category().strip();
    String name = request.name().strip();
    if (repository.existsByCategoryIgnoreCaseAndNameIgnoreCase(category, name)) {
      throw new ConflictException(DUPLICATE_CASTE);
    }
    AdmissionCasteCategory caste =
        AdmissionCasteCategory.builder()
            .category(category)
            .name(name)
            .subName(normalizeSubName(request.subName()))
            .build();
    return save(caste);
  }

  @Transactional(readOnly = true)
  public CasteListResponse list(StatusFilter status, int page, int size) {
    var pageable = PageRequest.of(page, size, Sort.by("category", "name", "id"));
    Page<AdmissionCasteCategory> castes =
        switch (status) {
          case ACTIVE -> repository.findByStatus(Status.ACTIVE, pageable);
          case TOMBSTONED -> repository.findByStatus(Status.TOMBSTONED, pageable);
          case ALL -> repository.findAll(pageable);
        };
    return CasteListResponse.from(castes.map(CasteResponse::from));
  }

  @Transactional(readOnly = true)
  public CasteResponse get(String identifier) {
    return CasteResponse.from(findActive(identifier, true));
  }

  @Transactional(readOnly = true)
  public AdmissionCasteCategory findActiveOrThrow(String identifier) {
    return findActive(identifier, true);
  }

  private AdmissionCasteCategory findActive(String identifier, boolean matchName) {
    String value = identifier.strip();
    AdmissionCasteCategory caste = repository.findById(value).orElse(null);
    if (caste != null) {
      if (caste.getStatus() != Status.ACTIVE) {
        throw new ResourceNotFoundException("Caste not found");
      }
      return caste;
    }

    return findActiveByCategoryOrName(value, matchName);
  }

  private AdmissionCasteCategory findActiveByCategoryOrName(String value, boolean matchName) {
    var limit = PageRequest.of(0, 2);
    List<AdmissionCasteCategory> matches =
        matchName
            ? repository.findByCategoryOrName(value, Status.ACTIVE, limit)
            : repository.findByStatusAndCategoryIgnoreCase(Status.ACTIVE, value, limit);
    if (matches.isEmpty()) {
      throw new ResourceNotFoundException("Caste not found");
    }
    if (matches.size() > 1) {
      throw new ConflictException("Multiple castes match. Use the caste ID.");
    }
    return matches.getFirst();
  }

  @Transactional(readOnly = true)
  public List<String> listNames() {
    return repository.findNamesByStatus(Status.ACTIVE);
  }

  @Transactional
  public CasteResponse update(String identifier, UpdateCasteRequest request) {
    AdmissionCasteCategory caste = findActive(identifier, false);
    String requestedCategory = request.category();
    String requestedName = request.name();
    String category = requestedCategory == null ? caste.getCategory() : requestedCategory.strip();
    String name = requestedName == null ? caste.getName() : requestedName.strip();
    if ((!category.equals(caste.getCategory()) || !name.equals(caste.getName()))
        && repository.existsByCategoryIgnoreCaseAndNameIgnoreCaseAndIdNot(
            category, name, caste.getId())) {
      throw new ConflictException(DUPLICATE_CASTE);
    }
    caste.setCategory(category);
    caste.setName(name);
    String subName = request.subName();
    if (subName != null) {
      caste.setSubName(normalizeSubName(subName));
    }
    return save(caste);
  }

  @Transactional
  public void delete(String identifier) {
    String value = identifier.strip();
    AdmissionCasteCategory caste =
        repository.findById(value).orElseGet(() -> findActiveByCategoryOrName(value, false));
    if (caste.getStatus() == Status.ACTIVE) {
      caste.setStatus(Status.TOMBSTONED);
    }
  }

  private CasteResponse save(AdmissionCasteCategory caste) {
    try {
      return CasteResponse.from(repository.saveAndFlush(caste));
    } catch (DataIntegrityViolationException exception) {
      if (exception.getCause() instanceof ConstraintViolationException violation
          && AdmissionCasteCategory.CATEGORY_NAME_CONSTRAINT.equals(
              violation.getConstraintName())) {
        throw new ConflictException(DUPLICATE_CASTE);
      }
      throw exception;
    }
  }

  private static @Nullable String normalizeSubName(@Nullable String subName) {
    return subName == null || subName.isBlank() ? null : subName.strip();
  }
}
