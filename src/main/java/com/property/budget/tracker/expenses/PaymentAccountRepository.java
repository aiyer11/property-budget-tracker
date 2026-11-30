package com.property.budget.tracker.expenses;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentAccountRepository
  extends JpaRepository<PaymentAccount, Long>
{
  List<PaymentAccount> findByIsActiveTrueOrderByNameAsc();

  boolean existsByNameIgnoreCase(String name);

  boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
