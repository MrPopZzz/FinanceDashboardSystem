package org.zorvyn.finance.service;

import java.time.LocalDate;
import java.util.List;

import org.zorvyn.finance.domain.Category;
import org.zorvyn.finance.domain.TransactionType;
import org.zorvyn.finance.dto.request.TransactionRequest;
import org.zorvyn.finance.dto.response.TransactionResponse;

public interface TransactionService {

	TransactionResponse createTransaction(TransactionRequest request, String email);
	
	TransactionResponse getTransactionById(Long id);
	
	List<TransactionResponse> getAllTransactions();
	
	List<TransactionResponse> getFilteredTransactions(
			TransactionType type, Category category, LocalDate from, LocalDate to);
	
	TransactionResponse updateTransaction(Long id, TransactionRequest request);
	
	void deleteTransaction(Long id);
}
