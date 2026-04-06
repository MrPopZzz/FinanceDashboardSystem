package org.zorvyn.finance.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DashboardResponse {

	// Summary
	private BigDecimal totalIncome;
	private BigDecimal totalExpenses;
	private BigDecimal netBalance;
	
	// Category breakdown
	private Map<String, BigDecimal> categoryTotals;
	
	// Trends
	private List<MonthlyTrend> monthlyTrends;
	
	// Recent Activity
	private List<TransactionResponse> recentTransactions;
}
