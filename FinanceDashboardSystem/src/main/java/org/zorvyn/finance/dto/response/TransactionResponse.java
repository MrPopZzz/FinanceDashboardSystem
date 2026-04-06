package org.zorvyn.finance.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.zorvyn.finance.domain.Category;
import org.zorvyn.finance.domain.TransactionType;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TransactionResponse {

	private Long id;
	private BigDecimal amount;
	private TransactionType type;
	private Category category;
	private LocalDate date;
	private String notes;
	private LocalDateTime createdAt;
	private String createdByEmail;
}
