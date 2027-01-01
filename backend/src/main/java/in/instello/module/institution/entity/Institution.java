package in.instello.module.institution.entity;

import in.instello.annotations.GeneratedCuid;
import in.instello.common.address.Address;
import in.instello.module.academicPattern.entity.AcademicPattern;
import in.instello.module.academicYear.AcademicYear;
import in.instello.module.admission.entity.AdmissionApplication;
import in.instello.module.admission.entity.AdmissionCategory;
import in.instello.module.admission.entity.ApplicationForm;
import in.instello.module.admission.entity.FieldGroup;
import in.instello.module.admission.entity.Intake;
import in.instello.module.faculty.Faculty;
import in.instello.module.fee.entity.BankAccount;
import in.instello.module.fee.entity.FeeCategory;
import in.instello.module.fee.entity.FeeType;
import in.instello.module.organization.entity.Organization;
import in.instello.module.programClass.ProgramClass;
import in.instello.module.programSubject.entity.ProgramSubject;
import in.instello.module.programSubject.entity.SubjectType;
import in.instello.module.student.Student;
import in.instello.module.subjectCatalog.Subject;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Collection;
import java.util.Locale;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.jspecify.annotations.Nullable;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(
    name = "institutions",
    uniqueConstraints = {
      @UniqueConstraint(name = Institution.UNIQUE_SLUG, columnNames = "slug"),
      @UniqueConstraint(name = Institution.UNIQUE_CODE, columnNames = "code")
    },
    check =
        @CheckConstraint(name = "ck_institution_slug_lowercase", constraint = "slug = lower(slug)"))
public class Institution {

  public static final String UNIQUE_SLUG = "uk_institution_slug";
  public static final String UNIQUE_CODE = "uk_institution_code";

  public static String normalizeSlug(String slug) {
    return slug.strip().toLowerCase(Locale.ROOT);
  }

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private String slug;

  private @Nullable String logo;

  @Column(nullable = false)
  private String code;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, name = "organization_id")
  private Organization organization;

  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, name = "academic_pattern_id")
  private AcademicPattern academicPattern;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY)
  private Collection<FieldGroup> fieldGroup;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY)
  private Collection<ApplicationForm> applicationForm;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY)
  private Collection<Intake> intakes;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY)
  private Collection<AdmissionApplication> admissionApplications;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY)
  private Collection<FeeCategory> feeCategories;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY)
  private Collection<FeeType> feeTypes;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY)
  private Collection<BankAccount> bankAccounts;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Collection<Faculty> faculty;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Collection<InstitutionMember> institutionMembers;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Collection<Subject> subjectCatalog;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Collection<ProgramClass> programClasses;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Collection<Student> student;

  @Embedded private Address address;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Collection<ProgramSubject> programSubjects;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Collection<SubjectType> subjectTypes;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Collection<AcademicYear> academicYear;

  @OneToMany(mappedBy = "institution", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Collection<AdmissionCategory> admissionCategory;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp private Instant updatedAt;
}
