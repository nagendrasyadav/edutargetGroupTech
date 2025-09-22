package com.edutarget.service.impl;

import com.edutarget.dto.*;
import com.edutarget.entity.Installment;
import com.edutarget.entity.PaymentTransaction;
import com.edutarget.entity.StudentFee;
import com.edutarget.entity.User;
import com.edutarget.exception.ConflictException;
import com.edutarget.exception.NotFoundException;
import com.edutarget.repository.InstallmentRepository;
import com.edutarget.repository.PaymentTransactionRepository;
import com.edutarget.repository.StudentFeeRepository;
import com.edutarget.service.contract.InstallmentService;
import com.edutarget.service.contract.UserContextService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class InstallmentServiceImpl implements InstallmentService {

    private final StudentFeeRepository studentFeeRepository;
    private final InstallmentRepository installmentRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final UserContextService userContextService;

    private String actorCode() {
        return userContextService.getCurrentUser().map(User::getUserCode).orElse("SYSTEM");
    }

    private Long actorId() {
        return userContextService.getCurrentUser().map(User::getId).orElse(null);
    }

    private static BigDecimal scale2(BigDecimal b) {
        return b == null ? BigDecimal.ZERO : b.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstallmentDto> getInstallments(String feeCode) {
        StudentFee fee = studentFeeRepository.findByFeeCode(feeCode)
                .orElseThrow(() -> new NotFoundException("Fee not found"));
        return fee.getInstallments().stream()
                .sorted(Comparator.comparing(Installment::getNumber))
                .map(i -> InstallmentDto.builder()
                        .number(i.getNumber())
                        .amount(i.getAmount())
                        .dueDate(i.getDueDate())
                        .paid(i.getPaid())
                        .paidAmount(i.getPaidAmount())
                        .paidDate(i.getPaidDate())
                        .collectedByCode(i.getCollectedByCode())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void createManualInstallments(String feeCode, CreateInstallmentsRequest req) {
        StudentFee fee = studentFeeRepository.findByFeeCode(feeCode)
                .orElseThrow(() -> new NotFoundException("Fee not found"));
        BigDecimal pending = scale2(fee.getPendingAmount());
        List<InstallmentCreateDto> list = req.getInstallments();
        BigDecimal sum = list.stream()
                .map(InstallmentCreateDto::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);

        if (sum.compareTo(pending) != 0) {
            throw new ConflictException("Installment amounts sum mismatch: pendingAmount=" + pending + ", suppliedSum=" + sum);
        }

        // remove existing installments if any (or choose to append) -> here we remove and add manual plan
        fee.getInstallments().clear();
        int count = list.size();
        for (InstallmentCreateDto dto : list) {
            Installment ins = Installment.builder()
                    .studentFee(fee)
                    .number(dto.getNumber())
                    .amount(dto.getAmount().setScale(2, RoundingMode.HALF_UP))
                    .dueDate(dto.getDueDate())
                    .paid(false)
                    .paidAmount(BigDecimal.ZERO)
                    .createdAt(Instant.now())
                    .build();
            fee.getInstallments().add(ins);
        }
        fee.setInstallmentCount(count);
        fee.setInstallmentMode("MANUAL");
        fee.setUpdatedAt(Instant.now());
        studentFeeRepository.save(fee);
    }

    @Override
    @Transactional
    public void createAutoInstallments(String feeCode, AutoInstallRequest req) {
        StudentFee fee = studentFeeRepository.findByFeeCode(feeCode)
                .orElseThrow(() -> new NotFoundException("Fee not found"));

        int count = req.getCount();
        BigDecimal pending = scale2(fee.getPendingAmount());
        if (pending.compareTo(BigDecimal.ZERO) <= 0) return;

        BigDecimal base = pending.divide(BigDecimal.valueOf(count), 2, RoundingMode.DOWN);
        BigDecimal totalBase = base.multiply(BigDecimal.valueOf(count));
        BigDecimal remainder = pending.subtract(totalBase).setScale(2, RoundingMode.HALF_UP);
        LocalDate firstDue = req.getFirstDueDate() == null ? LocalDate.now().plusMonths(1) : LocalDate.parse(req.getFirstDueDate());

        fee.getInstallments().clear();
        for (int i = 1; i <= count; i++) {
            BigDecimal amt = base;
            if (i == count) amt = amt.add(remainder);
            Installment ins = Installment.builder()
                    .studentFee(fee)
                    .number(i)
                    .amount(amt)
                    .dueDate(firstDue.plusMonths(i - 1))
                    .paid(false)
                    .paidAmount(BigDecimal.ZERO)
                    .createdAt(Instant.now())
                    .build();
            fee.getInstallments().add(ins);
        }
        fee.setInstallmentCount(count);
        fee.setInstallmentMode("AUTO");
        fee.setUpdatedAt(Instant.now());
        studentFeeRepository.save(fee);
    }

    @Override
    @Transactional
    public InstallmentDto payInstallment(String feeCode, Integer number, PaymentRequest req) {
        StudentFee fee = studentFeeRepository.findByFeeCode(feeCode)
                .orElseThrow(() -> new NotFoundException("Fee not found"));

        Installment installment = installmentRepository.findByStudentFeeIdAndNumber(fee.getId(), number)
                .orElseThrow(() -> new NotFoundException("Installment not found"));

        BigDecimal payAmt = scale2(req.getAmount());
        BigDecimal remaining = installment.getAmount().subtract(installment.getPaidAmount()).setScale(2, RoundingMode.HALF_UP);

        if (payAmt.compareTo(remaining) > 0) {
            throw new ConflictException("Payment amount exceeds installment remaining (remaining=" + remaining + ")");
        }

        try {
            // update installment
            BigDecimal newPaid = installment.getPaidAmount().add(payAmt).setScale(2, RoundingMode.HALF_UP);
            installment.setPaidAmount(newPaid);
            if (newPaid.compareTo(installment.getAmount()) == 0) {
                installment.setPaid(true);
                installment.setPaidDate(Instant.now());
            }
            installment.setCollectedBy(actorId());
            installment.setCollectedByCode(actorCode());
            installment.setUpdatedAt(Instant.now());
            installmentRepository.save(installment);

            // payment transaction
            PaymentTransaction tx = PaymentTransaction.builder()
                    .studentFeeId(fee.getId())
                    .installmentId(installment.getId())
                    .amount(payAmt)
                    .paymentMode(req.getPaymentMode())
                    .txReference(req.getTxReference())
                    .collectedBy(actorId())
                    .collectedByCode(actorCode())
                    .createdAt(Instant.now())
                    .build();
            paymentTransactionRepository.save(tx);

            // update fee pending
            BigDecimal newPending = fee.getPendingAmount().subtract(payAmt).setScale(2, RoundingMode.HALF_UP);
            fee.setPendingAmount(newPending.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newPending);
            if (fee.getPendingAmount().compareTo(BigDecimal.ZERO) == 0) {
                fee.setStatus("CLOSED");
            }
            fee.setUpdatedAt(Instant.now());
            studentFeeRepository.save(fee);

            return InstallmentDto.builder()
                    .number(installment.getNumber())
                    .amount(installment.getAmount())
                    .dueDate(installment.getDueDate())
                    .paid(installment.getPaid())
                    .paidAmount(installment.getPaidAmount())
                    .paidDate(installment.getPaidDate())
                    .collectedByCode(installment.getCollectedByCode())
                    .build();
        } catch (ObjectOptimisticLockingFailureException ex) {
            throw new ConflictException("Concurrent modification detected. Please retry.");
        }
    }

    @Override
    @Transactional
    public ApplyPaymentResultDto applyPaymentToNext(String feeCode, PaymentRequest req) {
        StudentFee fee = studentFeeRepository.findByFeeCode(feeCode)
                .orElseThrow(() -> new NotFoundException("Fee not found"));

        BigDecimal amount = scale2(req.getAmount());
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ConflictException("Amount must be > 0");
        }

        BigDecimal remainingPayment = amount;
        List<AppliedInstallmentDto> appliedList = new ArrayList<>();

        // get unpaid installments in order
        List<Installment> unpaid = fee.getInstallments().stream()
                .filter(i -> !i.getPaid())
                .sorted(Comparator.comparing(Installment::getNumber))
                .collect(Collectors.toList());

        for (Installment ins : unpaid) {
            if (remainingPayment.compareTo(BigDecimal.ZERO) <= 0) break;
            BigDecimal toPay = ins.getAmount().subtract(ins.getPaidAmount()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal apply = remainingPayment.min(toPay);
            if (apply.compareTo(BigDecimal.ZERO) <= 0) continue;

            // update installment
            ins.setPaidAmount(ins.getPaidAmount().add(apply));
            if (ins.getPaidAmount().compareTo(ins.getAmount()) == 0) {
                ins.setPaid(true);
                ins.setPaidDate(Instant.now());
            }
            ins.setCollectedBy(actorId());
            ins.setCollectedByCode(actorCode());
            ins.setUpdatedAt(Instant.now());
            installmentRepository.save(ins);

            // ledger
            PaymentTransaction tx = PaymentTransaction.builder()
                    .studentFeeId(fee.getId())
                    .installmentId(ins.getId())
                    .amount(apply)
                    .paymentMode(req.getPaymentMode())
                    .txReference(req.getTxReference())
                    .collectedBy(actorId())
                    .collectedByCode(actorCode())
                    .createdAt(Instant.now())
                    .build();
            paymentTransactionRepository.save(tx);

            appliedList.add(AppliedInstallmentDto.builder()
                    .installmentNumber(ins.getNumber())
                    .appliedAmount(apply)
                    .paid(ins.getPaid())
                    .build());

            remainingPayment = remainingPayment.subtract(apply);
        }

        if (remainingPayment.compareTo(BigDecimal.ZERO) > 0) {
            // We don't allow overpayment by default
            throw new ConflictException("Payment amount exceeds total pending. Overpaid amount: " + remainingPayment);
        }

        // update fee pending
        BigDecimal newPending = fee.getInstallments().stream()
                .map(i -> i.getAmount().subtract(i.getPaidAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2,RoundingMode.HALF_UP);
        fee.setPendingAmount(newPending);
        if (newPending.compareTo(BigDecimal.ZERO) == 0) fee.setStatus("CLOSED");
        fee.setUpdatedAt(Instant.now());
        studentFeeRepository.save(fee);

        int installmentsLeft = (int) fee.getInstallments().stream().filter(i -> !i.getPaid()).count();

        return ApplyPaymentResultDto.builder()
                .applied(appliedList)
                .pendingAmount(fee.getPendingAmount())
                .installmentsLeft(installmentsLeft)
                .build();
    }

    // add at end of InstallmentServiceImpl class
    public Page<Installment> findOverdue(LocalDate before, Pageable pageable) {
        return installmentRepository.findByPaidFalseAndDueDateBefore(before, pageable);
    }
}
