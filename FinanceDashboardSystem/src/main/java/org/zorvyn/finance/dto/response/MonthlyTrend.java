package org.zorvyn.finance.dto.response;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MonthlyTrend {

	private int year;
	private int month;
	private BigDecimal income;
	private BigDecimal expenses;
}
