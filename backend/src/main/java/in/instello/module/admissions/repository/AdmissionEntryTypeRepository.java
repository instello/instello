package in.instello.module.admissions.repository;

import in.instello.module.admissions.entity.AdmissionEntryType;
import in.instello.module.admissions.entity.AdmissionEntryType.Status;
import in.instello.module.institution.entity.Institution;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdmissionEntryTypeRepository extends JpaRepository<AdmissionEntryType, String> {
  List<AdmissionEntryType> findByInstitutionAndStatusOrderByNameAscIdAsc(
      Institution institution, Status status);

  Optional<AdmissionEntryType> findByInstitutionAndId(Institution institution, String id);

  boolean existsByInstitutionAndNameIgnoreCase(Institution institution, String name);

  boolean existsByInstitutionAndNameIgnoreCaseAndIdNot(
      Institution institution, String name, String id);
}
