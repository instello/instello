package in.instello.module.fee.repository;

import in.instello.module.fee.entity.BankAccount;
import in.instello.module.fee.entity.UpiAccount;
import in.instello.module.fee.entity.UpiAccount.Status;
import in.instello.module.institution.entity.Institution;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UpiAccountRepository extends JpaRepository<UpiAccount, String> {

  Optional<UpiAccount> findByInstitutionAndBankAccountAndId(
      Institution institution, BankAccount bankAccount, String id);

  Page<UpiAccount> findByInstitutionAndBankAccountAndStatusOrderByNameAscIdAsc(
      Institution institution, BankAccount bankAccount, Status status, Pageable pageable);

  boolean existsByInstitutionAndUpiIdIgnoreCaseAndStatus(
      Institution institution, String upiId, Status status);

  boolean existsByInstitutionAndUpiIdIgnoreCaseAndStatusAndIdNot(
      Institution institution, String upiId, Status status, String id);
}
