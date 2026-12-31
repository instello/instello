package in.instello.module.admission.repository;

import in.instello.module.admission.entity.AdmissionApplication;
import in.instello.module.admission.entity.ApplicationAnswer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationAnswerRepository extends JpaRepository<ApplicationAnswer, String> {

  List<ApplicationAnswer> findByApplicationId(AdmissionApplication application);
}
