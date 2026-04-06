package org.zorvyn.finance.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.zorvyn.finance.domain.TransactionType;
import org.zorvyn.finance.dto.response.DashboardResponse;
import org.zorvyn.finance.mapper.TransactionMapper;
import org.zorvyn.finance.repository.TransactionRepository;
import org.zorvyn.finance.service.impl.DashboardServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceImplTest {

    @Mock 
    private TransactionRepository transactionRepository;
    
    @Mock 
    private TransactionMapper transactionMapper;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    @Test
    void getSummaryReturnsCorrectNetBalance() {
        when(transactionRepository.sumByType(TransactionType.INCOME))
                .thenReturn(new BigDecimal("100000.00"));
        when(transactionRepository.sumByType(TransactionType.EXPENSE))
                .thenReturn(new BigDecimal("40000.00"));
        when(transactionRepository.sumGroupedByCategory())
                .thenReturn(List.of());
        when(transactionRepository.monthlyTrends(any(LocalDate.class)))
                .thenReturn(List.of());
        when(transactionRepository.findRecentTransactions())
                .thenReturn(List.of());
        when(transactionMapper.toResponseList(List.of()))
                .thenReturn(List.of());

        DashboardResponse result = dashboardService.getSummary();

        assertThat(result.getTotalIncome())
                .isEqualByComparingTo("100000.00");
        assertThat(result.getTotalExpenses())
                .isEqualByComparingTo("40000.00");
        assertThat(result.getNetBalance())
                .isEqualByComparingTo("60000.00");
    }

    @Test
    void getSummaryWithNoTransactionsReturnsZeroBalances() {
        when(transactionRepository.sumByType(TransactionType.INCOME))
                .thenReturn(BigDecimal.ZERO);
        when(transactionRepository.sumByType(TransactionType.EXPENSE))
                .thenReturn(BigDecimal.ZERO);
        when(transactionRepository.sumGroupedByCategory())
                .thenReturn(List.of());
        when(transactionRepository.monthlyTrends(any(LocalDate.class)))
                .thenReturn(List.of());
        when(transactionRepository.findRecentTransactions())
                .thenReturn(List.of());
        when(transactionMapper.toResponseList(List.of()))
                .thenReturn(List.of());

        DashboardResponse result = dashboardService.getSummary();

        assertThat(result.getNetBalance()).isEqualByComparingTo("0");
        assertThat(result.getRecentTransactions()).isEmpty();
        assertThat(result.getMonthlyTrends()).isEmpty();
    }

    @Test
    void getSummaryWithNegativeBalanceReflectsDeficit() {
        when(transactionRepository.sumByType(TransactionType.INCOME))
                .thenReturn(new BigDecimal("20000.00"));
        when(transactionRepository.sumByType(TransactionType.EXPENSE))
                .thenReturn(new BigDecimal("35000.00"));
        when(transactionRepository.sumGroupedByCategory())
                .thenReturn(List.of());
        when(transactionRepository.monthlyTrends(any(LocalDate.class)))
                .thenReturn(List.of());
        when(transactionRepository.findRecentTransactions())
                .thenReturn(List.of());
        when(transactionMapper.toResponseList(List.of()))
                .thenReturn(List.of());

        DashboardResponse result = dashboardService.getSummary();

        // Net balance should correctly show negative when expenses > income
        assertThat(result.getNetBalance())
                .isEqualByComparingTo("-15000.00");
    }
}