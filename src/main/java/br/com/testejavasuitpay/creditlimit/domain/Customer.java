package br.com.testejavasuitpay.creditlimit.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(length = 120)
	private String name;

	@NotNull
	private Boolean isVip;

	@NotNull
	@Column(precision = 19, scale = 2)
	private BigDecimal creditLimit;
}


