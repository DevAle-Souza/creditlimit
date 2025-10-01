package br.com.testejavasuitpay.creditlimit.service;

import br.com.testejavasuitpay.creditlimit.domain.CreditLimitHistory;
import br.com.testejavasuitpay.creditlimit.domain.Customer;
import br.com.testejavasuitpay.creditlimit.dto.CreditLimitDtos;
import br.com.testejavasuitpay.creditlimit.repository.CreditLimitHistoryRepository;
import br.com.testejavasuitpay.creditlimit.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class CreditLimitService {

	private final CustomerRepository customerRepository;
	private final CreditLimitHistoryRepository historyRepository;
	private final BigDecimal vipMinLimit;

	public CreditLimitService(CustomerRepository customerRepository,
							 CreditLimitHistoryRepository historyRepository,
							 @Value("${app.vip-min-limit}") BigDecimal vipMinLimit) {
		this.customerRepository = customerRepository;
		this.historyRepository = historyRepository;
		this.vipMinLimit = vipMinLimit;
	}

	public BigDecimal getCurrentLimit(Long customerId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));
		return customer.getCreditLimit();
	}

	public CreditLimitDtos.InfoResponse getInfo(Long customerId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));
		return new CreditLimitDtos.InfoResponse(customer.getId(), customer.getCreditLimit(), Boolean.TRUE.equals(customer.getIsVip()), vipMinLimit);
	}

	@Transactional
	public CreditLimitDtos.LimitResponse updateLimit(Long customerId, CreditLimitDtos.UpdateLimitRequest request) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));

		BigDecimal newLimit = request.newLimit();
		if (newLimit.compareTo(BigDecimal.ZERO) < 0) {
			throw new IllegalArgumentException("Limite não pode ser negativo");
		}
		if (Boolean.TRUE.equals(customer.getIsVip()) && newLimit.compareTo(vipMinLimit) < 0) {
			throw new IllegalArgumentException("Clientes VIP devem ter limite mínimo de " + vipMinLimit);
		}

		BigDecimal old = customer.getCreditLimit();
		customer.setCreditLimit(newLimit);
		customerRepository.save(customer);

		CreditLimitHistory h = CreditLimitHistory.builder()
				.customer(customer)
				.oldLimit(old)
				.newLimit(newLimit)
				.changedBy(request.changedBy())
				.changedAt(LocalDateTime.now())
				.build();
		historyRepository.save(h);

		return new CreditLimitDtos.LimitResponse(customer.getId(), customer.getCreditLimit(), Boolean.TRUE.equals(customer.getIsVip()));
	}

	public Page<CreditLimitHistory> getHistory(Long customerId, Pageable pageable) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));
		return historyRepository.findByCustomer(customer, pageable);
	}
}


