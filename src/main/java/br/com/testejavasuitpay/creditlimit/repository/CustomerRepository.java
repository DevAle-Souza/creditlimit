package br.com.testejavasuitpay.creditlimit.repository;

import br.com.testejavasuitpay.creditlimit.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}


