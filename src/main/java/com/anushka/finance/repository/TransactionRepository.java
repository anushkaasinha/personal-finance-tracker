package com.anushka.finance.repository;

import com.anushka.finance.model.Transaction;
import com.anushka.finance.model.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findByUserId(Long userId, Pageable pageable);

    Page<Transaction> findByUserIdAndType(Long userId, TransactionType type, Pageable pageable);

    Page<Transaction> findByUserIdAndCategory(Long userId, String category, Pageable pageable);

    List<Transaction> findByUserIdAndDateMonthAndDateYear(Long userId, int month, int year);

    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId " +
           "AND MONTH(t.date) = :month AND YEAR(t.date) = :year AND t.type = :type")
    List<Transaction> findByUserIdAndMonthAndYearAndType(
            @Param("userId") Long userId,
            @Param("month") int month,
            @Param("year") int year,
            @Param("type") TransactionType type);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.user.id = :userId AND MONTH(t.date) = :month " +
           "AND YEAR(t.date) = :year AND t.type = :type AND t.category = :category")
    BigDecimal sumAmountByUserAndMonthAndYearAndTypeAndCategory(
            @Param("userId") Long userId,
            @Param("month") int month,
            @Param("year") int year,
            @Param("type") TransactionType type,
            @Param("category") String category);
}
