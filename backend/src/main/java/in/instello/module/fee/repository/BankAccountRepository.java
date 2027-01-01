package in.instello.module.fee.repository;

import in.instello.module.fee.entity.BankAccount;
import in.instello.module.fee.entity.BankAccount.Status;
import in.instello.module.institution.entity.Institution;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankAccountRepository extends JpaRepository<BankAccount, String> {

  Optional<BankAccount> findByInstitutionAndId(Institution institution, String id);

  Page<BankAccount> findByInstitutionAndStatusOrderByBankNameAscIdAsc(
      Institution institution, Status status, Pageable pageable);

  boolean existsByInstitutionAndAccountNumber(Institution institution, String accountNumber);

  boolean existsByInstitutionAndAccountNumberAndIdNot(
      Institution institution, String accountNumber, String id);
}
