package com.example.thunderingherdafter.repository;

import com.example.thunderingherdafter.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    Page<Transaction> findByUserIdOrderByTimestampDesc(Long userId, Pageable pageable);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.userId = :userId")
    Long countTransactionsByUserId(@Param("userId") Long userId);
    
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.userId = :userId AND t.status = 'COMPLETED'")
    BigDecimal sumCompletedTransactionAmountsByUserId(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.userId = :userId AND t.status = 'FAILED'")
    Long countFailedTransactionsByUserId(@Param("userId") Long userId);
}
