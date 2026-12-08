package in.instello.module.student;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class StudentPhoneControllerTest {

  private static final String STUDENT = "/students/demo/computing/section-a/CS-2026-01";

  private final StudentService service = mock(StudentService.class);
  private final MockMvc mvc =
      MockMvcBuilders.standaloneSetup(new ClassStudentController(service)).build();

  @Test
  void updatesOnlyTheSelectedPhoneField() throws Exception {
    mvc.perform(
            patch(STUDENT + "/phones/fatherPrimaryPhoneNumber")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"phoneNumber":"9876543210"}
                    """))
        .andExpect(status().isOk());

    verify(service)
        .updatePhone(
            "demo",
            "computing",
            "section-a",
            "CS-2026-01",
            "fatherPrimaryPhoneNumber",
            "9876543210");
  }

  @Test
  void acceptsExplicitNullAndRejectsAnOmittedNumber() throws Exception {
    mvc.perform(
            patch(STUDENT + "/phones/fatherSecondaryPhoneNumber")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"phoneNumber":null}
                    """))
        .andExpect(status().isOk());

    verify(service)
        .updatePhone(
            "demo", "computing", "section-a", "CS-2026-01", "fatherSecondaryPhoneNumber", null);

    mvc.perform(
            patch(STUDENT + "/phones/fatherSecondaryPhoneNumber")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void rejectsInvalidPhoneNumbers() throws Exception {
    mvc.perform(
            patch(STUDENT + "/phones/primaryPhoneNumber")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"phoneNumber":"invalid"}
                    """))
        .andExpect(status().isBadRequest());
  }
}
