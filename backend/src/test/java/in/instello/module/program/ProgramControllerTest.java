package in.instello.module.program;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ProgramControllerTest {

  private final ProgramService service = mock(ProgramService.class);
  private final MockMvc mvc =
      MockMvcBuilders.standaloneSetup(new ProgramController(service))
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
}
