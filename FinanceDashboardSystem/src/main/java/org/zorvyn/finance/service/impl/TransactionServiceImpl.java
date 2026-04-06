package org.zorvyn.finance.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.zorvyn.finance.domain.Category;
import org.zorvyn.finance.domain.TransactionType;
import org.zorvyn.finance.dto.request.TransactionRequest;
import org.zorvyn.finance.dto.response.TransactionResponse;
import org.zorvyn.finance.entity.Transaction;
import org.zorvyn.finance.entity.User;
import org.zorvyn.finance.exception.ResourceNotFoundException;
import org.zorvyn.finance.mapper.TransactionMapper;
import org.zorvyn.finance.repository.TransactionRepository;
import org.zorvyn.finance.repository.UserRepository;
import org.zorvyn.finance.service.TransactionService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
	
	private final TransactionRepository transactionRepository;
	private final UserRepository userRepository;
	private final TransactionMapper transactionMapper;
	
	@Override
	public TransactionResponse createTransaction(TransactionRequest request, String email) {
		User creator = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
		
		Transaction transaction = transactionMapper.toEntity(request, creator);
		Transaction savedTransaction = transactionRepository.save(transaction);
		return transactionMapper.toResponse(savedTransaction);
	}

	@Override
	public TransactionResponse getTransactionById(Long id) {
		return transactionMapper.toResponse(null);
	}

	@Override
	public List<TransactionResponse> getAllTransactions() {
		return transactionMapper.toResponseList(transactionRepository.findByDeletedFalseOrderByDateDesc());
	}

	@Override
	public List<TransactionResponse> getFilteredTransactions(TransactionType type, Category category, LocalDate from,
			LocalDate to) {
		
		// All filters provided
		if(type != null && from != null && to != null) {
			return transactionMapper.toResponseList(
					transactionRepository.findByTypeAndDateBetweenAndDeletedFalse(type, from, to));
		}
		
		// Type filter only
		if(type != null) {
			return transactionMapper.toResponseList(transactionRepository.findByTypeAndDeletedFalse(type));
		}
		
		// Category filter only
		if(category != null) {
			return transactionMapper.toResponseList(transactionRepository.findByCategoryAndDeletedFalse(category));
		}
		
		// Date range only
		if(from != null && to != null) {
			return transactionMapper.toResponseList(transactionRepository.findByDateBetweenAndDeletedFalse(from, to));
		}
		
		// No filters - return all
		return getAllTransactions();
	}

	@Override
	public TransactionResponse updateTransaction(Long id, TransactionRequest request) {
		Transaction existingTransaction = findActiveById(id);
		
		existingTransaction.setAmount(request.getAmount());
		existingTransaction.setType(request.getType());
		existingTransaction.setCategory(request.getCategory());
		existingTransaction.setDate(request.getDate());
		existingTransaction.setNotes(request.getNotes());
		
		Transaction savedTransaction = transactionRepository.save(existingTransaction);
		return transactionMapper.toResponse(savedTransaction);
	}

	@Override
	public void deleteTransaction(Long id) {
		Transaction transaction = findActiveById(id);
		transaction.setDeleted(true);  // soft delete
		transactionRepository.save(transaction);
	}
	
	// Helper method
	private Transaction findActiveById(Long id) {
		Transaction transaction = transactionRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
		
		if(transaction.isDeleted()) {
			throw new ResourceNotFoundException("Transaction not found with id: " + id);
		}
		
		return transaction;
	}

}
