package in.instello.module.admission.entity;

import in.instello.annotations.GeneratedCuid;
import in.instello.module.institution.entity.Institution;
import in.instello.utils.ColumnTransformers;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Collection;
import lombok.*;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(
    name = "admission_categories",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_admission_categories_institution_name",
            columnNames = {"institution_id", "name"}))
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdmissionCategory {

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "institution_id", nullable = false, updatable = false)
  private Institution institution;

  @OneToMany(mappedBy = "admissionCategory", fetch = FetchType.LAZY)
  private Collection<Intake> intakes;

  @OneToMany(mappedBy = "admissionCategory", fetch = FetchType.LAZY)
  private Collection<AdmissionApplication> applications;

  @Column(name = "name", nullable = false)
  @ColumnTransformer(write = ColumnTransformers.TRIM)
  private String name;

  @Column(nullable = false)
  @Builder.Default
  private boolean archive = false;

  @CreationTimestamp
  @Column(nullable = false)
  private Instant createdAt;

  @UpdateTimestamp private Instant updatedAt;
}
