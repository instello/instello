package in.instello.module.admission.repository;

import in.instello.module.academicYear.AcademicYear;
import in.instello.module.admission.entity.AdmissionApplication;
import in.instello.module.admission.entity.AdmissionApplication.Status;
import in.instello.module.institution.entity.Institution;
import in.instello.module.program.Program;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AdmissionApplicationRepository
    extends JpaRepository<AdmissionApplication, String> {

  boolean existsByInstitutionAndAcademicYearAndEmailIgnoreCase(
      Institution institution, AcademicYear academicYear, String email);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<AdmissionApplication> findByInstitutionAndAcademicYearAndEmailIgnoreCase(
      Institution institution, AcademicYear academicYear, String email);

  @Query(
      """
      select application
      from AdmissionApplication application
      where application.institution = :institution
        and application.program = :program
        and application.academicYear = :academicYear
        and (application.id = :applicationIdentifier
          or lower(application.applicationNumber) = :applicationIdentifier)
      """)
  Optional<AdmissionApplication> findByScopeAndIdOrApplicationNumber(
      @Param("institution") Institution institution,
      @Param("program") Program program,
      @Param("academicYear") AcademicYear academicYear,
      @Param("applicationIdentifier") String applicationIdentifier);

  @Query(
      """
      select application
      from AdmissionApplication application
      where application.institution = :institution
        and application.academicYear = :academicYear
        and (application.id = :applicationIdentifier
          or lower(application.applicationNumber) = :applicationIdentifier)
      """)
  Optional<AdmissionApplication> findByInstitutionAndAcademicYearAndIdOrApplicationNumber(
      @Param("institution") Institution institution,
      @Param("academicYear") AcademicYear academicYear,
      @Param("applicationIdentifier") String applicationIdentifier);

  @Query(
      """
      select application
      from AdmissionApplication application
      left join application.admissionCasteCategory casteCategory
      where application.institution = :institution
        and application.program = :program
        and application.academicYear = :academicYear
        and (:status is null or application.status = :status)
        and (:entryType is null
          or lower(application.entryType.id) = :entryType
          or lower(application.entryType.name) = :entryType)
        and (:admissionCategory is null
          or lower(application.admissionCategory.id) = :admissionCategory
          or lower(application.admissionCategory.name) = :admissionCategory)
        and (:admissionCasteCategory is null
          or lower(casteCategory.id) = :admissionCasteCategory
          or lower(casteCategory.category) = :admissionCasteCategory
          or lower(casteCategory.name) = :admissionCasteCategory)
        and (:published is null
          or (:published = true and application.publishedAt is not null)
          or (:published = false and application.publishedAt is null))
        and (:search is null
          or lower(concat(application.firstName, ' ', application.lastName)) like :search
          or lower(application.firstName) like :search
          or lower(application.lastName) like :search
          or lower(application.email) like :search
          or lower(application.primaryPhone) like :search
          or lower(coalesce(application.secondaryPhone, '')) like :search
          or lower(concat(application.fatherFirstName, ' ', application.fatherLastName)) like :search
          or lower(coalesce(application.fatherPrimaryPhone, '')) like :search)
      order by application.createdAt desc
      """)
  Page<AdmissionApplication> findApplications(
      @Param("institution") Institution institution,
      @Param("program") Program program,
      @Param("academicYear") AcademicYear academicYear,
      @Param("status") @Nullable Status status,
      @Param("entryType") @Nullable String entryType,
      @Param("admissionCategory") @Nullable String admissionCategory,
      @Param("admissionCasteCategory") @Nullable String admissionCasteCategory,
      @Param("published") @Nullable Boolean published,
      @Param("search") @Nullable String search,
      Pageable pageable);

  @Query(
      value =
          """
          select coalesce(
              max(
                case
                  when lower(application_number) like concat(:institutionPrefix, :programAlias, '____%')
                    then cast(substring(application_number from char_length(:institutionPrefix) + char_length(:programAlias) + 5) as integer)
                  when lower(application_number) like concat(:institutionPrefix, '__', :programAlias, '%')
                    then cast(substring(application_number from char_length(:institutionPrefix) + char_length(:programAlias) + 3) as integer)
                  else null
                end),
              0)
          from admission_applications
          where institution_id = :institutionId
            and program_id = :programId
          """,
      nativeQuery = true)
  int findMaxSerialForInstitutionAndProgram(
      @Param("institutionId") String institutionId,
      @Param("programId") String programId,
      @Param("institutionPrefix") String institutionPrefix,
      @Param("programAlias") String programAlias);
}
