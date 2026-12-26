package in.instello.module.admissions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import in.instello.GlobalExceptionHandler;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.admissions.controller.AdmissionCasteCategoryController;
import in.instello.module.admissions.dto.casteCategory.CasteListResponse.StatusFilter;
import in.instello.module.admissions.dto.casteCategory.CasteResponse;
import in.instello.module.admissions.dto.casteCategory.CreateCasteRequest;
import in.instello.module.admissions.dto.casteCategory.UpdateCasteRequest;
import in.instello.module.admissions.entity.AdmissionCasteCategory.Status;
import in.instello.module.admissions.service.AdmissionCasteCategoryService;
import in.instello.support.PostgresJpaTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@PostgresJpaTest
@Import(AdmissionCasteCategoryService.class)
class AdmissionCasteCategoryTest {
  @Autowired private AdmissionCasteCategoryService service;
  @Autowired private EntityManager entityManager;

  @Test
  void createsAnActiveCasteAndRejectsDuplicatePairs() {
    var created = service.create(new CreateCasteRequest(" 2A ", " Sample caste ", " Branch "));
    assertThat(created.status()).isEqualTo(Status.ACTIVE);
    assertThat(created.category()).isEqualTo("2A");
    assertThat(created.name()).isEqualTo("Sample caste");
    assertThat(created.subName()).isEqualTo("Branch");
    assertThat(created.createdAt()).isNotNull();
    assertThat(created.updatedAt()).isNotNull();
    assertThatThrownBy(() -> create("2a", "sample CASTE")).isInstanceOf(ConflictException.class);
    assertThat(create("2A", "Another caste").id()).isNotEqualTo(created.id());
  }

  @Test
  void paginatesAndFiltersByStatus() {
    var second = create("2A", "Zulu");
    var first = create("2A", "Alpha");
    var retired = create("IIA", "Retired");
    service.delete(retired.id());
    entityManager.flush();
    entityManager.clear();

    var page = service.list(StatusFilter.ACTIVE, 0, 1);
    assertThat(page.content()).extracting(CasteResponse::id).containsExactly(first.id());
    assertThat(page.totalElements()).isEqualTo(2);
    assertThat(page.totalPages()).isEqualTo(2);
    assertThat(service.list(StatusFilter.ACTIVE, 1, 1).content())
        .extracting(CasteResponse::id)
        .containsExactly(second.id());
    assertThat(service.list(StatusFilter.TOMBSTONED, 0, 10).content())
        .extracting(CasteResponse::id)
        .containsExactly(retired.id());
    assertThat(service.list(StatusFilter.ALL, 0, 10).content())
        .extracting(CasteResponse::id)
        .containsExactly(first.id(), second.id(), retired.id());
  }

  @Test
  void looksUpByIdCategoryOrNameAndRejectsAmbiguousMatches() {
    var caste = create("IIA", "Sample caste");
    assertThat(service.get(caste.id()).id()).isEqualTo(caste.id());
    assertThat(service.get("iia").id()).isEqualTo(caste.id());
    assertThat(service.get("SAMPLE CASTE").id()).isEqualTo(caste.id());
    assertThatThrownBy(() -> service.get("2a")).isInstanceOf(ResourceNotFoundException.class);
    create("IIA", "Another caste");
    assertThatThrownBy(() -> service.get("iia")).isInstanceOf(ConflictException.class);
  }

  @Test
  void updatesByIdOrCategoryAndRejectsDuplicatePairs() {
    var caste = create("IIA", "Sample caste");
    create("2A", "Taken name");
    assertThat(service.update("iia", new UpdateCasteRequest(null, "Renamed", "Branch")).id())
        .isEqualTo(caste.id());
    var updated = service.update(caste.id(), new UpdateCasteRequest("2A", null, ""));
    assertThat(updated.category()).isEqualTo("2A");
    assertThat(updated.name()).isEqualTo("Renamed");
    assertThat(updated.subName()).isNull();
    assertThatThrownBy(
            () -> service.update(caste.id(), new UpdateCasteRequest(null, "TAKEN NAME", null)))
        .isInstanceOf(ConflictException.class);
    assertThatThrownBy(() -> service.update("2a", new UpdateCasteRequest(null, "Other name", null)))
        .isInstanceOf(ConflictException.class);
  }

  @Test
  void tombstonesByIdOrCategoryWithoutTreatingRomanNumeralsAsDigits() {
    var roman = create("IIA", "Roman category");
    assertThatThrownBy(() -> service.delete("2a")).isInstanceOf(ResourceNotFoundException.class);
    var other = create("IIA", "Another caste");
    assertThatThrownBy(() -> service.delete("iia")).isInstanceOf(ConflictException.class);
    service.delete(other.id());
    service.delete(other.id());
    service.delete("iia");
    entityManager.flush();
    entityManager.clear();

    assertThatThrownBy(() -> service.get(roman.id())).isInstanceOf(ResourceNotFoundException.class);
    assertThat(service.list(StatusFilter.TOMBSTONED, 0, 10).content())
        .extracting(CasteResponse::id)
        .containsExactlyInAnyOrder(roman.id(), other.id());
    assertThatThrownBy(() -> create("iia", "ROMAN CATEGORY")).isInstanceOf(ConflictException.class);
  }

  @Test
  void namesEndpointReturnsOnlyActiveNamesInNameOrder() throws Exception {
    create("2A", "Zulu");
    create("IIA", "Alpha");
    service.delete(create("2A", "Retired").id());

    MockMvcBuilders.standaloneSetup(new AdmissionCasteCategoryController(service))
        .setControllerAdvice(new GlobalExceptionHandler())
        .build()
        .perform(get("/castes/names"))
        .andExpect(status().isOk())
        .andExpect(content().json("[\"Alpha\", \"Zulu\"]"));
  }

  private CasteResponse create(String category, String name) {
    return service.create(new CreateCasteRequest(category, name, null));
  }
}
