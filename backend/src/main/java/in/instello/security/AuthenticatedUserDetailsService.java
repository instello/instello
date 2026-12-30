package in.instello.security;

import in.instello.module.user.entity.User;
import in.instello.module.user.repository.UserRepository;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticatedUserDetailsService implements UserDetailsService {

  private final UserRepository userRepository;

  @Override
  public UserDetails loadUserByUsername(String email) {
    String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
    User user =
        userRepository
            .findWithAuthoritiesByEmailIgnoreCase(normalizedEmail)
            .filter(found -> found.getEmailVerifiedAt() != null)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));

    List<GrantedAuthority> authorities =
        user.getAuthorities() == null
            ? List.of()
            : user.getAuthorities().stream()
                .map(authority -> authority.getAuthority().toGrantedAuthority())
                .toList();
    return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
        .password("")
        .authorities(authorities)
        .build();
  }
}
