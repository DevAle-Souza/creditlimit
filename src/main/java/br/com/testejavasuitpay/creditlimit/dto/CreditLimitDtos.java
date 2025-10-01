package br.com.testejavasuitpay.creditlimit.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class CreditLimitDtos {

	public record UpdateLimitRequest(
			@NotNull @DecimalMin(value = "0.00") BigDecimal newLimit,
			@NotNull String changedBy
	) {}

	public record LimitResponse(Long customerId, BigDecimal creditLimit, boolean isVip) {}

	public record InfoResponse(Long customerId, BigDecimal creditLimit, boolean isVip, BigDecimal vipMinLimit) {}

}


