package br.com.testejavasuitpay.creditlimit.controller;

import br.com.testejavasuitpay.creditlimit.domain.CreditLimitHistory;
import br.com.testejavasuitpay.creditlimit.dto.CreditLimitDtos;
import br.com.testejavasuitpay.creditlimit.service.CreditLimitService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/credit-limit")
public class CreditLimitController {

	private final CreditLimitService service;

	public CreditLimitController(CreditLimitService service) {
		this.service = service;
	}

	@GetMapping("/{customerId}")
	public ResponseEntity<BigDecimal> getCurrent(@PathVariable Long customerId) {
		return ResponseEntity.ok(service.getCurrentLimit(customerId));
	}

	@GetMapping("/{customerId}/info")
	public ResponseEntity<CreditLimitDtos.InfoResponse> info(@PathVariable Long customerId) {
		return ResponseEntity.ok(service.getInfo(customerId));
	}

	@PreAuthorize("hasRole('CREDIT_LIMIT_ADMIN')")
	@PutMapping("/{customerId}")
	public ResponseEntity<CreditLimitDtos.LimitResponse> update(@PathVariable Long customerId,
															 @Valid @RequestBody CreditLimitDtos.UpdateLimitRequest request) {
		return ResponseEntity.ok(service.updateLimit(customerId, request));
	}

	@GetMapping("/{customerId}/history")
	public ResponseEntity<Page<CreditLimitHistory>> history(@PathVariable Long customerId, Pageable pageable) {
		return ResponseEntity.ok(service.getHistory(customerId, pageable));
	}
}


