package in.instello.module.admissionEnrollmentType;

import in.instello.module.admissionEnrollmentType.AdmissionEnrollmentType.Status;
import in.instello.module.institution.entity.Institution;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdmissionEnrollmentTypeRepository
    extends JpaRepository<AdmissionEnrollmentType, String> {
  List<AdmissionEnrollmentType> findByInstitutionAndStatusOrderByNameAscIdAsc(
      Institution institution, Status status);

  Optional<AdmissionEnrollmentType> findByInstitutionAndId(Institution institution, String id);

  boolean existsByInstitutionAndNameIgnoreCase(Institution institution, String name);

  boolean existsByInstitutionAndNameIgnoreCaseAndIdNot(
      Institution institution, String name, String id);
}
