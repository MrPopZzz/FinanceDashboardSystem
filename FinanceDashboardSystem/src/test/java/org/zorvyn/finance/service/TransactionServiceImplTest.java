package org.zorvyn.finance.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.zorvyn.finance.domain.Category;
import org.zorvyn.finance.domain.Role;
import org.zorvyn.finance.domain.TransactionType;
import org.zorvyn.finance.dto.request.TransactionRequest;
import org.zorvyn.finance.dto.response.TransactionResponse;
import org.zorvyn.finance.entity.Transaction;
import org.zorvyn.finance.entity.User;
import org.zorvyn.finance.exception.ResourceNotFoundException;
import org.zorvyn.finance.mapper.TransactionMapper;
import org.zorvyn.finance.repository.TransactionRepository;
import org.zorvyn.finance.repository.UserRepository;
import org.zorvyn.finance.service.impl.TransactionServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock 
    private TransactionRepository transactionRepository;
    
    @Mock 
    private UserRepository userRepository;
    
    @Mock 
    private TransactionMapper transactionMapper;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private User mockUser;
    private Transaction mockTransaction;
    private TransactionRequest transactionRequest;
    private TransactionResponse transactionResponse;

    @BeforeEach
    void setUp() {
        mockUser = User.builder()
                .id(1L)
                .fullName("Sayan C")
                .email("sayan@gmail.com")
                .role(Role.ADMIN)
                .active(true)
                .build();

        mockTransaction = Transaction.builder()
                .id(1L)
                .amount(new BigDecimal("50000.00"))
                .type(TransactionType.INCOME)
                .category(Category.SALARY)
                .date(LocalDate.of(2025, 4, 1))
                .notes("April salary")
                .deleted(false)
                .createdBy(mockUser)
                .createdAt(LocalDateTime.now())
                .build();

        transactionRequest = new TransactionRequest();
        transactionRequest.setAmount(new BigDecimal("50000.00"));
        transactionRequest.setType(TransactionType.INCOME);
        transactionRequest.setCategory(Category.SALARY);
        transactionRequest.setDate(LocalDate.of(2025, 4, 1));
        transactionRequest.setNotes("April salary");

        transactionResponse = TransactionResponse.builder()
                .id(1L)
                .amount(new BigDecimal("50000.00"))
                .type(TransactionType.INCOME)
                .category(Category.SALARY)
                .date(LocalDate.of(2025, 4, 1))
                .notes("April salary")
                .createdByEmail("sayan@gmail.com")
                .build();
    }

    // Create tests
    @Test
    void createWithValidRequestReturnsTransactionResponse() {
        when(userRepository.findByEmail("sayan@gmail.com"))
                .thenReturn(Optional.of(mockUser));
        when(transactionMapper.toEntity(transactionRequest, mockUser))
                .thenReturn(mockTransaction);
        when(transactionRepository.save(mockTransaction))
                .thenReturn(mockTransaction);
        when(transactionMapper.toResponse(mockTransaction))
                .thenReturn(transactionResponse);

        TransactionResponse result =
                transactionService.createTransaction(transactionRequest, "sayan@gmail.com");

        assertThat(result).isNotNull();
        assertThat(result.getAmount()).isEqualByComparingTo("50000.00");
        assertThat(result.getType()).isEqualTo(TransactionType.INCOME);
        assertThat(result.getCreatedByEmail()).isEqualTo("sayan@gmail.com");

        verify(transactionRepository, times(1)).save(mockTransaction);
    }

    @Test
    void createWithUnknownEmailThrowsResourceNotFoundException() {
        when(userRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                transactionService.createTransaction(transactionRequest, "unknown@gmail.com"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("unknown@gmail.com");

        verify(transactionRepository, never()).save(any());
    }

    // GetById tests
    @Test
    void getByIdWithValidIdReturnsTransactionResponse() {
        when(transactionRepository.findById(1L))
                .thenReturn(Optional.of(mockTransaction));
        when(transactionMapper.toResponse(mockTransaction))
                .thenReturn(transactionResponse);

        TransactionResponse result = transactionService.getTransactionById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getByIdWithInvalidIdThrowsResourceNotFoundException() {
        when(transactionRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.getTransactionById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
        verify(transactionMapper, never()).toResponse(any());
    }

    @Test
    void getByIdWithDeletedTransactionThrowsResourceNotFoundException() {
        mockTransaction.setDeleted(true);
        when(transactionRepository.findById(1L))
                .thenReturn(Optional.of(mockTransaction));

        // Deleted transactions should be treated as not found
        assertThatThrownBy(() -> transactionService.getTransactionById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // Get all tests
    @Test
    void getAllReturnsOnlyNonDeletedTransactions() {
        when(transactionRepository.findByDeletedFalseOrderByDateDesc())
                .thenReturn(List.of(mockTransaction));
        when(transactionMapper.toResponseList(List.of(mockTransaction)))
                .thenReturn(List.of(transactionResponse));

        List<TransactionResponse> result = transactionService.getAllTransactions();

        assertThat(result).hasSize(1);
        verify(transactionRepository, times(1))
                .findByDeletedFalseOrderByDateDesc();
    }

    @Test
    void getAllWithNoTransactionsReturnsEmptyList() {
        when(transactionRepository.findByDeletedFalseOrderByDateDesc())
                .thenReturn(List.of());
        when(transactionMapper.toResponseList(List.of()))
                .thenReturn(List.of());

        List<TransactionResponse> result = transactionService.getAllTransactions();

        assertThat(result).isEmpty();
    }

    // Update tests
    @Test
    void updateWithValidIdUpdatesAndReturnsResponse() {
        transactionRequest.setAmount(new BigDecimal("55000.00"));
        transactionRequest.setNotes("Corrected amount");

        when(transactionRepository.findById(1L))
                .thenReturn(Optional.of(mockTransaction));
        when(transactionRepository.save(mockTransaction))
                .thenReturn(mockTransaction);
        when(transactionMapper.toResponse(mockTransaction))
                .thenReturn(transactionResponse);

        transactionService.updateTransaction(1L, transactionRequest);

        // Verify fields were actually updated on the entity
        assertThat(mockTransaction.getAmount())
                .isEqualByComparingTo("55000.00");
        assertThat(mockTransaction.getNotes())
                .isEqualTo("Corrected amount");

        verify(transactionRepository, times(1)).save(mockTransaction);
    }

    @Test
    void updateWithInvalidIdThrowsResourceNotFoundException() {
        when(transactionRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                transactionService.updateTransaction(99L, transactionRequest))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(transactionRepository, never()).save(any());
    }

    // Delete tests
    @Test
    void deleteWithValidIdSoftDeletesTransaction() {
        when(transactionRepository.findById(1L))
                .thenReturn(Optional.of(mockTransaction));

        transactionService.deleteTransaction(1L);

        // Verify soft delete — deleted flag set to true, record not removed
        assertThat(mockTransaction.isDeleted()).isTrue();
        verify(transactionRepository, times(1)).save(mockTransaction);
        verify(transactionRepository, never()).delete(any());
    }

    @Test
    void deleteWithInvalidIdThrowsResourceNotFoundException() {
        when(transactionRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.deleteTransaction(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteAlreadyDeletedTransactionThrowsResourceNotFoundException() {
        mockTransaction.setDeleted(true);
        when(transactionRepository.findById(1L))
                .thenReturn(Optional.of(mockTransaction));

        assertThatThrownBy(() -> transactionService.deleteTransaction(1L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(transactionRepository, never()).save(any());
    }
}
