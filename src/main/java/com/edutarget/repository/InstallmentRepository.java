package com.edutarget.repository;

import com.edutarget.entity.Installment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InstallmentRepository extends JpaRepository<Installment, Long> {
    List<Installment> findByStudentFeeIdOrderByNumberAsc(Long studentFeeId);
    Optional<Installment> findByStudentFeeIdAndNumber(Long studentFeeId, Integer number);
    Page<Installment> findByPaidFalseAndDueDateBefore(LocalDate before, Pageable pageable);
    Page<Installment> findByCollectedBy(Long collectedBy, Pageable pageable);
}
