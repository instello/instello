package in.instello.module.accessRequest;

import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import in.instello.config.web.WebConfiguration;
import in.instello.module.accessRequest.dto.CreateAccessRequestResponse;
import in.instello.module.accessRequest.entity.AccessRequestStatus;
import in.instello.redis.RedisService;
import in.instello.security.ApiAccessDeniedHandler;
import in.instello.security.ApiAuthenticationEntryPoint;
import in.instello.security.ApiErrorWriter;
import in.instello.security.SecurityConfiguration;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Answers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(AccessRequestController.class)
@Import({
  SecurityConfiguration.class,
  ApiAuthenticationEntryPoint.class,
  ApiAccessDeniedHandler.class,
  ApiErrorWriter.class,
  WebConfiguration.class
})
class AccessRequestControllerTest {

  private static final String BASE = "/v1/access-requests";

  private static final String VALID_SUBMISSION =
      """
      {"organizationName":"Acme","firstName":"Olivia","lastName":"Owner",
       "email":"owner@example.com","phone":"9876543210",
       "address":{"lineOne":"1 Main St","city":"Chennai",
                  "state":"Tamil Nadu","postalCode":"600001"}}
      """;

  @Autowired private MockMvc mockMvc;

  @MockitoBean private AccessRequestService accessRequestService;
  @MockitoBean private UserDetailsService userDetailsService;

  // ---- Redis beans required by `redisConnectionCheck` in InstelloApplication ----
  // @WebMvcTest does not auto-configure Redis, so we provide mocks.
  // Deep stubs prevent NPEs if the startup runner calls e.g. factory.getConnection().ping().
  // Keep only the one(s) matching the parameter type of redisConnectionCheck;
  // extras are harmless.
  @MockitoBean(answers = Answers.RETURNS_DEEP_STUBS)
  private RedisConnectionFactory redisConnectionFactory;

  @MockitoBean(answers = Answers.RETURNS_DEEP_STUBS)
  private StringRedisTemplate stringRedisTemplate;

  @MockitoBean private RedisService redisService;

  static Stream<Arguments> adminEndpoints() {
    return Stream.of(
        arguments(HttpMethod.GET, BASE),
        arguments(HttpMethod.GET, BASE + "/ar1"),
        arguments(HttpMethod.PATCH, BASE + "/ar1"),
        arguments(HttpMethod.POST, BASE + "/ar1/approve"),
        arguments(HttpMethod.POST, BASE + "/ar1/reject"),
        arguments(HttpMethod.POST, BASE + "/ar1/resend-invitation"));
  }

  private ResultActions call(HttpMethod method, String url) throws Exception {
    String body = url.endsWith("/reject") ? "{\"reason\":\"incomplete\"}" : "{}";
    return mockMvc.perform(
        request(method, url).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body));
  }

  // ---------- public submit endpoint ----------

  @Test
  void submitWithValidBodyReturns201WithLocation() throws Exception {
    when(accessRequestService.submit(any(), anyString()))
        .thenReturn(new CreateAccessRequestResponse("ar1", AccessRequestStatus.PENDING));

    mockMvc
        .perform(
            post(BASE)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_SUBMISSION))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.id").value("ar1"))
        .andExpect(jsonPath("$.status").value("PENDING"));
  }

  @Test
  void submitWithInvalidBodyReturns400() throws Exception {
    mockMvc
        .perform(post(BASE).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(accessRequestService);
  }

  @Test
  void submitWithoutCsrfTokenIsForbidden() throws Exception {
    mockMvc
        .perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(VALID_SUBMISSION))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.message").value("CSRF token is missing"));

    verifyNoInteractions(accessRequestService);
  }

  // ---------- admin endpoints ----------

  @ParameterizedTest
  @MethodSource("adminEndpoints")
  void adminEndpointsRequireLogin(HttpMethod method, String url) throws Exception {
    call(method, url)
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"));

    verifyNoInteractions(accessRequestService);
  }

  @ParameterizedTest
  @MethodSource("adminEndpoints")
  @WithMockUser(roles = "OWNER")
  void adminEndpointsAreForbiddenForNonAdmins(HttpMethod method, String url) throws Exception {
    call(method, url)
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("FORBIDDEN"));

    verifyNoInteractions(accessRequestService);
  }

  @ParameterizedTest
  @MethodSource("adminEndpoints")
  @WithMockUser(roles = "ADMIN")
  void adminEndpointsWorkForAdmins(HttpMethod method, String url) throws Exception {
    call(method, url).andExpect(status().isOk());
  }
}
