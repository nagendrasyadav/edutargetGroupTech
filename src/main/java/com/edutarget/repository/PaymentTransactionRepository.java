package com.edutarget.repository;

import com.edutarget.entity.PaymentTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    Page<PaymentTransaction> findByCollectedBy(Long collectedBy, Pageable pageable);
    Page<PaymentTransaction> findByStudentFeeId(Long studentFeeId, Pageable pageable);

    @Query(value = "SELECT COALESCE(SUM(pt.amount),0) FROM payment_transaction pt WHERE pt.collector_id = :collectorId AND (:from IS NULL OR pt.created_at >= :from) AND (:to IS NULL OR pt.created_at <= :to)", nativeQuery = true)
    BigDecimal sumAmountByCollectorBetween(@Param("collectorId") Long collectorId,
                                           @Param("from") java.sql.Timestamp from,
                                           @Param("to") java.sql.Timestamp to);

    @Query(value = "SELECT COUNT(*) FROM payment_transaction pt WHERE pt.collector_id = :collectorId AND (:from IS NULL OR pt.created_at >= :from) AND (:to IS NULL OR pt.created_at <= :to)", nativeQuery = true)
    Long countByCollectorBetween(@Param("collectorId") Long collectorId,
                                 @Param("from") java.sql.Timestamp from,
                                 @Param("to") java.sql.Timestamp to);

    // aggregate by collector (top performers)
    @Query(value = "SELECT pt.collector_id, SUM(pt.amount) as total_collected, COUNT(*) as txn_count FROM payment_transaction pt WHERE (:from IS NULL OR pt.created_at >= :from) AND (:to IS NULL OR pt.created_at <= :to) GROUP BY pt.collector_id ORDER BY total_collected DESC", nativeQuery = true)
    List<Object[]> findTotalCollectedGroupByCollector(@Param("from") java.sql.Timestamp from,
                                                      @Param("to") java.sql.Timestamp to);
}
