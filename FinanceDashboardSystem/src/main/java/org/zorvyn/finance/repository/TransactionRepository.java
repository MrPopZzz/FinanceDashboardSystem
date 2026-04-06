package org.zorvyn.finance.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zorvyn.finance.domain.Category;
import org.zorvyn.finance.domain.TransactionType;
import org.zorvyn.finance.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

	List<Transaction> findByDeletedFalseOrderByDateDesc();
	
	List<Transaction> findByTypeAndDeletedFalse(TransactionType type);
	
	List<Transaction> findByCategoryAndDeletedFalse(Category category);
	
	List<Transaction> findByDateBetweenAndDeletedFalse(LocalDate from, LocalDate to);
	
	List<Transaction> findByTypeAndDateBetweenAndDeletedFalse(TransactionType type, LocalDate from, LocalDate to);
	
	// Database aggregations
	@Query("select coalesce(sum(t.amount), 0) from Transaction t " +
			"where t.type = :type and t.deleted = false")
	BigDecimal sumByType(@Param("type") TransactionType type);
	
	@Query("select t.category, coalesce(sum(t.amount), 0) from Transaction t " +
			"where t.deleted = false " +
			"group by t.category")
	List<Object[]> sumGroupedByCategory();
	
	@Query("select function('MONTH', t.date), function('YEAR', t.date), " +
			"t.type, coalesce(sum(t.amount), 0) " +
			"from Transaction t " +
			"where t.deleted = false " +
			"and t.date >= :from " +
			"group by function('YEAR', t.date), function('MONTH', t.date), t.type " +
			"order by function('YEAR', t.date), function('MONTH', t.date)")
	List<Object[]> monthlyTrends(@Param("from") LocalDate from);
	
	@Query("select t from Transaction t " +
			"where t.deleted = false " +
			"order by t.createdAt desc " +
			"limit 10")
	List<Transaction> findRecentTransactions();
}
