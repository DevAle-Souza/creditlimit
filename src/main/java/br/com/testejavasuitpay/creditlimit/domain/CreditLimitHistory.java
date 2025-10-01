package br.com.testejavasuitpay.creditlimit.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "credit_limit_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditLimitHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "customer_id")
	private Customer customer;

	@Column(precision = 19, scale = 2, nullable = false)
	private BigDecimal oldLimit;

	@Column(precision = 19, scale = 2, nullable = false)
	private BigDecimal newLimit;

	@Column(length = 120, nullable = false)
	private String changedBy;

	@Column(nullable = false)
	private LocalDateTime changedAt;
}


