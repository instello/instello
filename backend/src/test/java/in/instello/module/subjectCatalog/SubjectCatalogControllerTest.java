package in.instello.module.subjectCatalog;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import in.instello.GlobalExceptionHandler;
import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.subjectCatalog.dto.CreateSubjectResponse;
import in.instello.module.subjectCatalog.dto.SubjectArchiveResponse;
import in.instello.module.subjectCatalog.dto.UpdateSubjectRequest;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class SubjectCatalogControllerTest {

  private static final String BASE = "/subjects-catalog/inst-1";
  private static final PageRequest DEFAULT_PAGE =
      PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));

  private final SubjectCatalogService service = mock(SubjectCatalogService.class);
  private final MockMvc mvc =
      MockMvcBuilders.standaloneSetup(new SubjectCatalogController(service))
          .setControllerAdvice(new GlobalExceptionHandler())
          .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
          .build();

  @Test
  void createReturns201() throws Exception {
    when(service.create(any(), eq("inst-1")))
        .thenReturn(new CreateSubjectResponse("sub-1", "Maths"));

    mvc.perform(
            post(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"name\":\"Maths\",\"code\":\"MAT101\",\"colorHash\":\"#1E88E5\",\"alias\":\"math\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value("sub-1"));
  }

  @Test
  void invalidCreateReturns400WithFieldErrors() throws Exception {
    mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Maths\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(content().string(containsString("colorHash")));
    verifyNoInteractions(service);
  }

  @Test
  void updateArchiveAndUnarchiveAreRoutedToTheService() throws Exception {
    mvc.perform(
            patch(BASE + "/math")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Applied Maths\"}"))
        .andExpect(status().isOk());
    verify(service)
        .update(new UpdateSubjectRequest("Applied Maths", null, null, null), "inst-1", "math");

    when(service.archive("inst-1", "math"))
        .thenReturn(new SubjectArchiveResponse("sub-1", "Maths", true));
    mvc.perform(patch(BASE + "/math/archive"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.archive").value(true));

    when(service.unarchive("inst-1", "math"))
        .thenReturn(new SubjectArchiveResponse("sub-1", "Maths", false));
    mvc.perform(patch(BASE + "/math/unarchive"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.archive").value(false));
  }

  @Test
  void serviceExceptionsMapTo404And400() throws Exception {
    when(service.show("inst-1", "missing"))
        .thenThrow(new ResourceNotFoundException("Subject not found"));
    mvc.perform(get(BASE + "/missing")).andExpect(status().isNotFound());

    when(service.archive("inst-1", "math"))
        .thenThrow(new BadRequestException("Subject archived already"));
    mvc.perform(patch(BASE + "/math/archive")).andExpect(status().isBadRequest());
  }

  @Test
  void activeListUsesDefaultPagination() throws Exception {
    mvc.perform(get(BASE)).andExpect(status().isOk());
    verify(service).list("inst-1", null, DEFAULT_PAGE);
  }

  @Test
  void archiveListRoutesToListArchivesNotShow() throws Exception {
    mvc.perform(get(BASE + "/archive")).andExpect(status().isOk());
    verify(service).listArchives("inst-1", null, DEFAULT_PAGE);
    verify(service, never()).show(any(), any());
  }
}
