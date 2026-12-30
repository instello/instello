package in.instello.security;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.SessionManagementConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

  @Bean
  SecurityFilterChain securityFilterChain(
      HttpSecurity http,
      SecurityContextRepository securityContextRepository,
      ApiAuthenticationEntryPoint authenticationEntryPoint,
      ApiAccessDeniedHandler accessDeniedHandler,
      WebAuthnProperties webAuthnProperties,
      ApplicationLockFilter applicationLockFilter)
      throws Exception {
    return http.cors(Customizer.withDefaults())
        .csrf(Customizer.withDefaults())
        .securityContext(context -> context.securityContextRepository(securityContextRepository))
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers("/error")
                    .permitAll()
                    .requestMatchers("/api-docs/**", "/scalar", "/scalar/**")
                    .permitAll()
                    .requestMatchers(
                        HttpMethod.POST, "/v{version}/auth/otp", "/v{version}/auth/verify-otp")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/v{version}/auth/csrf-token")
                    .permitAll()

                    // Owner onboarding: preview + accept an invitation, then verify the email with
                    // an OTP
                    .requestMatchers(HttpMethod.GET, "/v{version}/organizations/invitations")
                    .permitAll()
                    .requestMatchers(
                        HttpMethod.POST, "/v{version}/organizations/invitations/accept")
                    .permitAll()
                    .requestMatchers(HttpMethod.POST, "/v{version}/auth/email-verification/**")
                    .permitAll()

                    // Anybody can create access request
                    .requestMatchers(HttpMethod.POST, "/v{version}/access-requests")
                    .permitAll()
                    .requestMatchers("/v{version}/access-requests/**")
                    .hasRole("ADMIN")
                    .anyRequest()
                    .authenticated())
        .exceptionHandling(
            exceptions ->
                exceptions
                    .authenticationEntryPoint(authenticationEntryPoint)
                    .accessDeniedHandler(accessDeniedHandler))
        .formLogin(AbstractHttpConfigurer::disable)
        .httpBasic(AbstractHttpConfigurer::disable)
        .webAuthn(
            webAuthn ->
                webAuthn
                    .rpId(webAuthnProperties.rpId())
                    .rpName(webAuthnProperties.rpName())
                    .disableDefaultRegistrationPage(true)
                    .allowedOrigins(webAuthnProperties.allowedOriginValues()))
        .addFilterBefore(applicationLockFilter, UsernamePasswordAuthenticationFilter.class)
        .sessionManagement(
            session ->
                session
                    .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                    .sessionFixation(
                        SessionManagementConfigurer.SessionFixationConfigurer::changeSessionId))
        .build();
  }

  @Bean
  SecurityContextRepository securityContextRepository() {
    return new DelegatingSecurityContextRepository(
        new RequestAttributeSecurityContextRepository(),
        new HttpSessionSecurityContextRepository());
  }

  @Bean
  FilterRegistrationBean<ApplicationLockFilter> applicationLockFilterRegistration(
      ApplicationLockFilter applicationLockFilter) {
    FilterRegistrationBean<ApplicationLockFilter> registration =
        new FilterRegistrationBean<>(applicationLockFilter);
    registration.setEnabled(false);
    return registration;
  }
}
