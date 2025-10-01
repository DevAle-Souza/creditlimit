package br.com.testejavasuitpay.creditlimit.repository;

import br.com.testejavasuitpay.creditlimit.domain.CreditLimitHistory;
import br.com.testejavasuitpay.creditlimit.domain.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreditLimitHistoryRepository extends JpaRepository<CreditLimitHistory, Long> {
	Page<CreditLimitHistory> findByCustomer(Customer customer, Pageable pageable);
}


