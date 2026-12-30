package in.instello.module.user.entity;

import in.instello.annotations.GeneratedCuid;
import in.instello.module.admission.entity.AdmissionApplication;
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

  // For platform administrators there will be no password
  @Column(columnDefinition = "TEXT")
  private @Nullable String passwordHash;

  @Column(columnDefinition = "TIMESTAMP")
  private @Nullable Instant emailVerifiedAt;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp private @Nullable Instant updatedAt;

  @OneToMany(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private @Nullable List<Authority> authorities;

  @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
  private @Nullable UserProfile userProfile;

  @OneToMany(mappedBy = "reviewedBy", fetch = FetchType.LAZY)
  private List<AdmissionApplication> reviewedApplications;

  @OneToMany(mappedBy = "unapprovedBy", fetch = FetchType.LAZY)
  private List<AdmissionApplication> unapprovedApplications;

  @OneToMany(mappedBy = "approvedBy", fetch = FetchType.LAZY)
  private List<AdmissionApplication> approvedApplications;

  @OneToMany(mappedBy = "rejectedBy", fetch = FetchType.LAZY)
  private List<AdmissionApplication> rejectedApplications;

  @OneToMany(mappedBy = "withdrawnBy", fetch = FetchType.LAZY)
  private List<AdmissionApplication> withdrawnApplications;

  @OneToMany(mappedBy = "publishedBy", fetch = FetchType.LAZY)
  private List<AdmissionApplication> publishedApplications;
}
