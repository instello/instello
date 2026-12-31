package in.instello.module.fee.repository;

import in.instello.module.academicPattern.entity.AcademicStage;
import in.instello.module.academicYear.AcademicYear;
import in.instello.module.admission.entity.AdmissionCasteCategory;
import in.instello.module.admission.entity.AdmissionCategory;
import in.instello.module.admission.entity.AdmissionEntryType;
import in.instello.module.fee.entity.FeeCategory;
import in.instello.module.fee.entity.FeePlan;
import in.instello.module.fee.entity.FeePlan.Status;
import in.instello.module.fee.entity.FeePlanComponent;
import in.instello.module.fee.entity.FeeType;
import in.instello.module.institution.entity.Institution;
import in.instello.module.program.Program;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FeePlanRepository extends JpaRepository<FeePlan, String> {

  boolean existsByInstitutionAndKey(Institution institution, String key);

  boolean existsByInstitutionAndKeyAndIdNot(Institution institution, String key, String id);

  @Query(
      """
      select plan from FeePlan plan
      where plan.institution = :institution
        and (plan.id = :identifier or lower(plan.key) = lower(:identifier))
      order by case when plan.id = :identifier then 0 else 1 end, plan.id
      """)
  List<FeePlan> findByInstitutionAndIdentifier(
      @Param("institution") Institution institution, @Param("identifier") String identifier);

  List<FeePlan> findByInstitutionAndFeeCategoryOrderByNameAsc(
      Institution institution, FeeCategory feeCategory);

  @Query(
      """
      select distinct plan from FeePlan plan
      join plan.components component
      where plan.institution = :institution
        and component.feeType = :feeType
        and component.status = :componentStatus
      order by plan.name, plan.id
      """)
  List<FeePlan> findByInstitutionAndActiveComponentType(
      @Param("institution") Institution institution,
      @Param("feeType") FeeType feeType,
      @Param("componentStatus") FeePlanComponent.Status componentStatus);

  @Query(
      """
      select case when count(plan) > 0 then true else false end
      from FeePlan plan
      where plan.institution = :institution
        and plan.feeCategory = :feeCategory
        and ((:program is null and plan.program is null) or plan.program = :program)
        and ((:academicYear is null and plan.academicYear is null) or plan.academicYear = :academicYear)
        and ((:academicStage is null and plan.academicStage is null) or plan.academicStage = :academicStage)
        and ((:entryType is null and plan.entryType is null) or plan.entryType = :entryType)
        and ((:admissionCategory is null and plan.admissionCategory is null) or plan.admissionCategory = :admissionCategory)
        and ((:casteCategory is null and plan.casteCategory is null) or plan.casteCategory = :casteCategory)
      """)
  boolean existsByScope(
      @Param("institution") Institution institution,
      @Param("feeCategory") FeeCategory feeCategory,
      @Param("program") @Nullable Program program,
      @Param("academicYear") @Nullable AcademicYear academicYear,
      @Param("academicStage") @Nullable AcademicStage academicStage,
      @Param("entryType") @Nullable AdmissionEntryType entryType,
      @Param("admissionCategory") @Nullable AdmissionCategory admissionCategory,
      @Param("casteCategory") @Nullable AdmissionCasteCategory casteCategory);

  @Query(
      """
      select case when count(plan) > 0 then true else false end
      from FeePlan plan
      where plan.institution = :institution
        and plan.id <> :excludedId
        and plan.feeCategory = :feeCategory
        and ((:program is null and plan.program is null) or plan.program = :program)
        and ((:academicYear is null and plan.academicYear is null) or plan.academicYear = :academicYear)
        and ((:academicStage is null and plan.academicStage is null) or plan.academicStage = :academicStage)
        and ((:entryType is null and plan.entryType is null) or plan.entryType = :entryType)
        and ((:admissionCategory is null and plan.admissionCategory is null) or plan.admissionCategory = :admissionCategory)
        and ((:casteCategory is null and plan.casteCategory is null) or plan.casteCategory = :casteCategory)
      """)
  boolean existsByScopeAndIdNot(
      @Param("institution") Institution institution,
      @Param("feeCategory") FeeCategory feeCategory,
      @Param("program") @Nullable Program program,
      @Param("academicYear") @Nullable AcademicYear academicYear,
      @Param("academicStage") @Nullable AcademicStage academicStage,
      @Param("entryType") @Nullable AdmissionEntryType entryType,
      @Param("admissionCategory") @Nullable AdmissionCategory admissionCategory,
      @Param("casteCategory") @Nullable AdmissionCasteCategory casteCategory,
      @Param("excludedId") String excludedId);

  @Query(
      """
      select plan from FeePlan plan
      left join plan.program program
      left join plan.academicYear academicYear
      left join plan.academicStage academicStage
      left join plan.entryType entryType
      left join plan.admissionCategory admissionCategory
      left join plan.casteCategory casteCategory
      where plan.institution = :institution
        and (:status is null or plan.status = :status)
        and (:feeCategory is null or plan.feeCategory = :feeCategory)
        and (:program is null or plan.program is null or plan.program = :program)
        and (:academicYear is null or plan.academicYear is null or plan.academicYear = :academicYear)
        and (:academicStage is null or plan.academicStage is null or plan.academicStage = :academicStage)
        and (:entryType is null or plan.entryType is null or plan.entryType = :entryType)
        and (:admissionCategory is null or plan.admissionCategory is null or plan.admissionCategory = :admissionCategory)
        and (:casteCategory is null or plan.casteCategory is null or plan.casteCategory = :casteCategory)
        and (
          :search is null
          or lower(plan.name) like :search
          or lower(plan.key) like :search
          or lower(coalesce(plan.description, '')) like :search
          or lower(plan.feeCategoryNameSnapshot) like :search
          or lower(plan.feeCategory.name) like :search
          or lower(program.name) like :search
          or lower(academicYear.label) like :search
          or lower(academicStage.name) like :search
          or lower(entryType.name) like :search
          or lower(admissionCategory.name) like :search
          or lower(casteCategory.name) like :search
        )
      order by lower(plan.name), plan.id
      """)
  Page<FeePlan> search(
      @Param("institution") Institution institution,
      @Param("status") @Nullable Status status,
      @Param("feeCategory") @Nullable FeeCategory feeCategory,
      @Param("program") @Nullable Program program,
      @Param("academicYear") @Nullable AcademicYear academicYear,
      @Param("academicStage") @Nullable AcademicStage academicStage,
      @Param("entryType") @Nullable AdmissionEntryType entryType,
      @Param("admissionCategory") @Nullable AdmissionCategory admissionCategory,
      @Param("casteCategory") @Nullable AdmissionCasteCategory casteCategory,
      @Param("search") @Nullable String search,
      Pageable pageable);
}
