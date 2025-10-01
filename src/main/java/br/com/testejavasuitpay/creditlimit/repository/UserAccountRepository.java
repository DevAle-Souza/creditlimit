package br.com.testejavasuitpay.creditlimit.repository;

import br.com.testejavasuitpay.creditlimit.domain.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
	Optional<UserAccount> findByUsername(String username);
}


