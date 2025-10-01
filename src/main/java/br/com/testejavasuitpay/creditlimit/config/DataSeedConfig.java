package br.com.testejavasuitpay.creditlimit.config;

import br.com.testejavasuitpay.creditlimit.domain.Customer;
import br.com.testejavasuitpay.creditlimit.repository.CustomerRepository;
import br.com.testejavasuitpay.creditlimit.domain.UserAccount;
import br.com.testejavasuitpay.creditlimit.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataSeedConfig {

	@Bean
	CommandLineRunner seed(CustomerRepository customers, UserAccountRepository users, PasswordEncoder encoder) {
		return args -> {
			if (customers.count() == 0) {
				customers.save(Customer.builder().name("Cliente Comum").isVip(false).creditLimit(new BigDecimal("500.00")).build());
				customers.save(Customer.builder().name("Cliente VIP").isVip(true).creditLimit(new BigDecimal("2000.00")).build());
			}

			if (users.count() == 0) {
				users.save(UserAccount.builder()
						.username("admin")
						.passwordHash(encoder.encode("admin"))
						.enabled(true)
						.roles(java.util.Set.of("CREDIT_LIMIT_ADMIN", "USER"))
						.build());
				users.save(UserAccount.builder()
						.username("user")
						.passwordHash(encoder.encode("user"))
						.enabled(true)
						.roles(java.util.Set.of("USER"))
						.build());
			}
		};
	}
}


