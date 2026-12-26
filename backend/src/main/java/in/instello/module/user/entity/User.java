package in.instello.module.user.entity;

import in.instello.annotations.GeneratedCuid;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.List;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.jspecify.annotations.Nullable;

@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "users")
public class User {

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @Column(nullable = false, unique = true)
  private String email;

  @Column(columnDefinition = "TIMESTAMP")
  private @Nullable Instant emailVerifiedAt;

  @Column(name = "lock_timeout_minutes")
  private @Nullable Integer lockTimeoutMinutes;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp private @Nullable Instant updatedAt;

  @OneToMany(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private @Nullable List<Authority> authorities;

  @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
  private @Nullable UserProfile userProfile;
}
