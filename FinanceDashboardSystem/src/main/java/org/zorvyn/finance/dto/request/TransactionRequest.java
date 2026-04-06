package org.zorvyn.finance.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.zorvyn.finance.domain.Category;
import org.zorvyn.finance.domain.TransactionType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransactionRequest {

	@NotNull(message = "Amount is required")
	@DecimalMin(value = "0.01", message = "Amount must be greater than zero")
	private BigDecimal amount;
	
	@NotNull(message = "Transaction type is required")
	private TransactionType type;
	
	@NotNull(message = "Category is required")
	private Category category;
	
	@NotNull(message = "Date is required")
	private LocalDate date;
	
	private String notes;
}
