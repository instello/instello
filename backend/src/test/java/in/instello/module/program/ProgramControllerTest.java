package in.instello.module.program;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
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
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.program.dto.CreateProgramRequest;
import in.instello.module.program.dto.CreateProgramResponse;
import in.instello.module.program.dto.ProgramArchiveResponse;
import in.instello.module.program.dto.ProgramResponse;
import in.instello.module.program.dto.UpdateProgramAliasRequest;
import in.instello.module.program.dto.UpdateProgramNameRequest;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ProgramControllerTest {

  private static final String BASE = "/programs/inst-1";
  private static final Instant TIME = Instant.parse("2026-01-01T00:00:00Z");

  private final ProgramService service = mock(ProgramService.class);
  private final MockMvc mvc =
      MockMvcBuilders.standaloneSetup(new ProgramController(service))
          .setControllerAdvice(new GlobalExceptionHandler())
          .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
          .build();

  @ParameterizedTest
  @CsvSource({", false", "false, false", "true, true"})
  void listUsesTheRequestedArchiveStatus(String archived, boolean expected) throws Exception {
    var request = get("/programs/demo-institution").param("page", "0").param("size", "20");
    if (archived != null) {
      request.param("archived", archived);
    }

    mvc.perform(request).andExpect(status().isOk());

    verify(service).listByScope("demo-institution", expected, null, PageRequest.of(0, 20));
  }

  @Test
  void listPassesTheSearchTermToTheService() throws Exception {
    mvc.perform(get(BASE).param("search", "comp").param("page", "0").param("size", "20"))
        .andExpect(status().isOk());

    verify(service).listByScope("inst-1", false, "comp", PageRequest.of(0, 20));
  }

  @Test
  void createReturns201() throws Exception {
    when(service.create(any(), eq("inst-1")))
        .thenReturn(new CreateProgramResponse("p1", "Computer Engineering"));

    mvc.perform(
            post(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Computer Engineering\",\"alias\":\"computer-engineering\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value("p1"));

    verify(service)
        .create(new CreateProgramRequest("Computer Engineering", "computer-engineering"), "inst-1");
  }

  @Test
  void invalidCreateReturns400WithFieldErrors() throws Exception {
    mvc.perform(
            post(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\" \",\"alias\":\"bad alias\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(content().string(containsString("name")))
        .andExpect(content().string(containsString("alias")));

    verifyNoInteractions(service);
  }

  @Test
  void showReturnsTheProgram() throws Exception {
    when(service.show("inst-1", "cs"))
        .thenReturn(new ProgramResponse("p1", "Computer Engineering", "cs", false, TIME, TIME));

    mvc.perform(get(BASE + "/cs"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.alias").value("cs"))
        .andExpect(jsonPath("$.archived").value(false));
  }

  @Test
  void nameUpdateAliasUpdateArchiveAndUnarchiveAreRoutedToTheService() throws Exception {
    mvc.perform(
            patch(BASE + "/cs")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Computer Science\"}"))
        .andExpect(status().isOk());
    verify(service).update(new UpdateProgramNameRequest("Computer Science"), "inst-1", "cs");

    mvc.perform(
            patch(BASE + "/cs/alias")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"alias\":\"new-cs\"}"))
        .andExpect(status().isOk());
    verify(service).updateAlias(new UpdateProgramAliasRequest("new-cs"), "inst-1", "cs");

    when(service.archive("inst-1", "cs"))
        .thenReturn(new ProgramArchiveResponse("p1", "Computer Engineering", true));
    mvc.perform(patch(BASE + "/cs/archive"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.archive").value(true));

    when(service.unarchive("inst-1", "cs"))
        .thenReturn(new ProgramArchiveResponse("p1", "Computer Engineering", false));
    mvc.perform(patch(BASE + "/cs/unarchive"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.archive").value(false));
  }

  @Test
  void serviceExceptionsMapTo404409And400() throws Exception {
    when(service.show("inst-1", "missing"))
        .thenThrow(new ResourceNotFoundException("Program not found"));
    mvc.perform(get(BASE + "/missing")).andExpect(status().isNotFound());

    when(service.create(any(), eq("inst-1")))
        .thenThrow(new ConflictException("Program alias is already in use in this institution"));
    mvc.perform(
            post(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Computer\",\"alias\":\"cs\"}"))
        .andExpect(status().isConflict());

    when(service.archive("inst-1", "cs"))
        .thenThrow(new BadRequestException("Program archived already"));
    mvc.perform(patch(BASE + "/cs/archive")).andExpect(status().isBadRequest());
  }
}
