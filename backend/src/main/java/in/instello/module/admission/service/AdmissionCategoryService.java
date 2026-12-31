package in.instello.module.admission.service;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.admission.dto.category.AdmissionCategoryArchiveResponse;
import in.instello.module.admission.dto.category.AdmissionCategoryResponse;
import in.instello.module.admission.dto.category.CreateAdmissionCategoryRequest;
import in.instello.module.admission.dto.category.UpdateAdmissionCategoryRequest;
import in.instello.module.admission.dto.category.UpdateAdmissionCategoryResponse;
import in.instello.module.admission.entity.AdmissionCategory;
import in.instello.module.admission.repository.AdmissionCategoryRepository;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import java.time.Instant;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdmissionCategoryService {

  private static final String DUPLICATE_NAME = "Category exists already";

  private final InstitutionRepository institutionRepository;
  private final AdmissionCategoryRepository admissionCategoryRepository;

  public AdmissionCategoryService(
      InstitutionRepository institutionRepository,
      AdmissionCategoryRepository admissionCategoryRepository) {
    this.institutionRepository = institutionRepository;
    this.admissionCategoryRepository = admissionCategoryRepository;
  }

  @Transactional
  public CreateResult create(CreateAdmissionCategoryRequest request, String institutionIdentifier) {
    Institution institution = findInstitution(institutionIdentifier);
    String name = request.name().strip();

    AdmissionCategory existing =
        admissionCategoryRepository
            .findByInstitutionAndNameIgnoreCase(institution, name)
            .orElse(null);
    if (existing != null) {
      if (!existing.isArchive()) {
        throw new ConflictException(DUPLICATE_NAME);
      }
      existing.setArchive(false);
      existing.setCreatedAt(Instant.now());
      existing.setUpdatedAt(Instant.now());
      return new CreateResult(
          AdmissionCategoryResponse.from(admissionCategoryRepository.saveAndFlush(existing)), true);
    }

    AdmissionCategory category =
        AdmissionCategory.builder().institution(institution).name(name).build();
    return new CreateResult(
        AdmissionCategoryResponse.from(admissionCategoryRepository.saveAndFlush(category)), false);
  }

  public record CreateResult(AdmissionCategoryResponse category, boolean restored) {}

  @Transactional(readOnly = true)
  public List<AdmissionCategoryResponse> list(
      String institutionIdentifier, @Nullable String search) {
    Institution institution = findInstitution(institutionIdentifier);

    String searchTerm = search == null ? "" : search.strip();
    return admissionCategoryRepository
        .listByInstitution(institution, searchTerm, false, false)
        .stream()
        .map(AdmissionCategoryResponse::from)
        .toList();
  }

  @Transactional(readOnly = true)
  public AdmissionCategoryResponse get(String institutionIdentifier, String categoryId) {
    return AdmissionCategoryResponse.from(findCategory(institutionIdentifier, categoryId));
  }

  @Transactional(readOnly = true)
  public AdmissionCategory findActiveOrThrow(Institution institution, String categoryId) {
    AdmissionCategory category =
        admissionCategoryRepository
            .findByInstitutionAndId(institution, categoryId.strip())
            .orElseThrow(() -> new ResourceNotFoundException("Admission category not found"));
    if (category.isArchive()) {
      throw new ConflictException("The selected admission category is archived");
    }
    return category;
  }

  @Transactional
  public UpdateAdmissionCategoryResponse update(
      UpdateAdmissionCategoryRequest request, String institutionIdentifier, String categoryId) {
    AdmissionCategory category = findCategory(institutionIdentifier, categoryId);
    String name = request.name().strip();
    if (existsName(category.getInstitution(), name, category.getId())) {
      throw new ConflictException(DUPLICATE_NAME);
    }

    category.setName(name);
    return UpdateAdmissionCategoryResponse.from(admissionCategoryRepository.save(category));
  }

  @Transactional
  public AdmissionCategoryArchiveResponse archive(String institutionIdentifier, String categoryId) {
    AdmissionCategory category = findCategory(institutionIdentifier, categoryId);
    if (category.isArchive()) {
      throw new BadRequestException("Admission category is already archived");
    }

    category.setArchive(true);
    return AdmissionCategoryArchiveResponse.from(admissionCategoryRepository.save(category));
  }

  @Transactional
  public AdmissionCategoryArchiveResponse unarchive(
      String institutionIdentifier, String categoryId) {
    AdmissionCategory category = findCategory(institutionIdentifier, categoryId);
    if (!category.isArchive()) {
      throw new BadRequestException("Admission category is not archived");
    }
    category.setArchive(false);
    return AdmissionCategoryArchiveResponse.from(admissionCategoryRepository.save(category));
  }

  private AdmissionCategory findCategory(String institutionIdentifier, String categoryId) {
    Institution institution = findInstitution(institutionIdentifier);
    return admissionCategoryRepository
        .findByInstitutionAndId(institution, categoryId)
        .orElseThrow(() -> new ResourceNotFoundException("Admission category not found"));
  }

  private Institution findInstitution(String institution) {
    return institutionRepository
        .findByIdentifier(institution)
        .orElseThrow(() -> new ResourceNotFoundException("InstitutionId not found"));
  }

  private boolean existsName(Institution institution, String name, String excludedId) {
    return admissionCategoryRepository.existsByInstitutionAndNameIgnoreCaseAndIdNot(
        institution, name, excludedId);
  }
}
