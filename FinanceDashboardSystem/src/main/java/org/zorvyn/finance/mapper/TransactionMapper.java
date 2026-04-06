package org.zorvyn.finance.mapper;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.zorvyn.finance.dto.request.TransactionRequest;
import org.zorvyn.finance.dto.response.TransactionResponse;
import org.zorvyn.finance.entity.Transaction;
import org.zorvyn.finance.entity.User;

@Component
public class TransactionMapper {

	public TransactionResponse toResponse(Transaction transaction) {
		return TransactionResponse.builder()
				.id(transaction.getId())
				.amount(transaction.getAmount())
				.type(transaction.getType())
				.category(transaction.getCategory())
				.date(transaction.getDate())
				.notes(transaction.getNotes())
				.createdAt(transaction.getCreatedAt())
				.createdByEmail(transaction.getCreatedBy().getEmail())
				.build();
	}
	
	public Transaction toEntity(TransactionRequest request, User createdBy) {
		return Transaction.builder()
				.amount(request.getAmount())
				.type(request.getType())
				.category(request.getCategory())
				.date(request.getDate())
				.notes(request.getNotes())
				.createdBy(createdBy)
				.deleted(false)
				.build();
	}
	
	public List<TransactionResponse> toResponseList(List<Transaction> transactions) {
		return transactions.stream()
				.map(this::toResponse)
				.collect(Collectors.toList());
	}
}
