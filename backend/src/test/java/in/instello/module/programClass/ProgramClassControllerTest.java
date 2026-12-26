package in.instello.module.programClass;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import in.instello.module.academicPattern.dto.AcademicStageResponse;
import in.instello.module.programClass.dto.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ProgramClassControllerTest {

  private final ProgramClassService service = mock(ProgramClassService.class);
  private final MockMvc mvc =
      MockMvcBuilders.standaloneSetup(new ProgramClassController(service)).build();

  @Test
  void createReturns201() throws Exception {
    when(service.createProgramClass(any(), eq("inst"), eq("prog")))
        .thenReturn(new CreateProgramClassResponse("id1", "section a", "sec-a"));

    mvc.perform(
            post("/classes/inst/prog")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Section A\",\"alias\":\"sec-a\",\"academicStage\":\"s1\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value("id1"))
        .andExpect(jsonPath("$.alias").value("sec-a"));
  }

  @Test
  void createWithBlankNameReturns400() throws Exception {
    mvc.perform(
            post("/classes/inst/prog")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"alias\":\"sec-a\",\"academicStage\":\"s1\"}"))
        .andExpect(status().isBadRequest());

    verify(service, never()).createProgramClass(any(), any(), any());
  }

  @Test
  void showResolvesClassFromPath() throws Exception {
    AcademicStageResponse stage =
        new AcademicStageResponse(
            "stage1", "Sem 1", "s1", "desc", 1, 1, Instant.EPOCH, Instant.EPOCH);
    when(service.show("inst", "prog", "sec-a"))
        .thenReturn(
            new ProgramClassResponse(
                "id1",
                "inst-id",
                "prog-id",
                "section a",
                "sec-a",
                stage,
                Instant.EPOCH,
                Instant.EPOCH));

    mvc.perform(get("/classes/inst/prog/sec-a"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("id1"));
  }

  @Test
  void updateNameReturnsUpdatedName() throws Exception {
    when(service.updateName(any(), eq("inst"), eq("prog"), eq("sec-a")))
        .thenReturn(new UpdateProgramClassNameResponse("id1", "section b"));

    mvc.perform(
            patch("/classes/inst/prog/sec-a")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Section B\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("section b"));
  }

  @Test
  void updateAliasReturnsUpdatedAlias() throws Exception {
    when(service.updateAlias(any(), eq("inst"), eq("prog"), eq("sec-a")))
        .thenReturn(new UpdateProgramClassAliasResponse("id1", "sec-b"));

    mvc.perform(
            patch("/classes/inst/prog/sec-a/alias")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"alias\":\"sec-b\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.alias").value("sec-b"));
  }
}
