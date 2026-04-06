package org.zorvyn.finance.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.zorvyn.finance.domain.TransactionType;
import org.zorvyn.finance.dto.response.DashboardResponse;
import org.zorvyn.finance.dto.response.MonthlyTrend;
import org.zorvyn.finance.dto.response.TransactionResponse;
import org.zorvyn.finance.mapper.TransactionMapper;
import org.zorvyn.finance.repository.TransactionRepository;
import org.zorvyn.finance.service.DashboardService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {
	
	private final TransactionRepository transactionRepository;
	private final TransactionMapper transactionMapper;
	
	@Override
	public DashboardResponse getSummary() {
		
		// Totals
		BigDecimal totalIncome = transactionRepository.sumByType(TransactionType.INCOME);
		BigDecimal totalExpense = transactionRepository.sumByType(TransactionType.EXPENSE);
		BigDecimal netBalance = totalIncome.subtract(totalExpense);
		
		// Category breakdown
		List<Object[]> categoryRows = transactionRepository.sumGroupedByCategory();
		Map<String, BigDecimal> categoryTotals = new HashMap<>();
		
		for(Object[] row: categoryRows) {
			String categoryName = row[0].toString();
			BigDecimal total = (BigDecimal) row[1];
			
			categoryTotals.put(categoryName, total);
		}
		
		// Monthly trends - last 6 months
		LocalDate sixMonthsAgo = LocalDate.now().minusMonths(6);
		List<Object[]> trendRows = transactionRepository.monthlyTrends(sixMonthsAgo);
		List<MonthlyTrend> monthlyTrends = buildMonthlyTrends(trendRows);
		
		// Recent transactions
		List<TransactionResponse> recent = transactionMapper.toResponseList(
				transactionRepository.findRecentTransactions());
		
		return DashboardResponse.builder()
				.totalIncome(totalIncome)
				.totalExpenses(totalExpense)
				.netBalance(netBalance)
				.categoryTotals(categoryTotals)
				.monthlyTrends(monthlyTrends)
				.recentTransactions(recent)
				.build();
	}
	
	// Helper method
	private List<MonthlyTrend> buildMonthlyTrends(List<Object[]> rows) {
		
		// Each row: [month, year, type, total]
		// We need to merge income and expense rows for the same month into one object
		Map<String, MonthlyTrend.MonthlyTrendBuilder> builderMap = new HashMap<>();
		
		for(Object[] row: rows) {
			int month = ((Number) row[0]).intValue();
			int year = ((Number) row[1]).intValue();
			TransactionType type = TransactionType.valueOf(row[2].toString());
			BigDecimal total = (BigDecimal) row[3];
			
			String key = year + "-" + month;
			
			builderMap.computeIfAbsent(key, k -> 
							MonthlyTrend.builder()
								.year(year)
								.month(month)
								.income(BigDecimal.ZERO)
								.expenses(BigDecimal.ZERO)
			);
			
			MonthlyTrend.MonthlyTrendBuilder builder = builderMap.get(key);
			
			if(type == TransactionType.INCOME) {
				builder.income(total);
			} else {
				builder.expenses(total);
			}
		}
		
		List<MonthlyTrend> result = new ArrayList<>();
		
		for(MonthlyTrend.MonthlyTrendBuilder b: builderMap.values()) {
			result.add(b.build());
		}
		
		result.sort((a, b) -> {
			if(a.getYear() != b.getYear()) {
				return a.getYear() - b.getYear();
			}
			
			return a.getMonth() - b.getMonth();
		});
		
		return result;
	}

}
