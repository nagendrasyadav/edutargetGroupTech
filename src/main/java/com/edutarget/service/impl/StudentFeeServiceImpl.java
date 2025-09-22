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
import com.edutarget.service.contract.FeeService;
import com.edutarget.service.contract.UserContextService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class StudentFeeServiceImpl implements FeeService {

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
    @Transactional
    public StudentFeeDto createFee(CreateFeeRequest req) {
        // basic validations
        BigDecimal original = scale2(req.getOriginalAmount());
        BigDecimal discount = scale2(req.getDiscountAmount());
        if (discount.compareTo(original) > 0) {
            throw new ConflictException("Discount cannot exceed original amount.");
        }
        BigDecimal finalAmount = original.subtract(discount);
        BigDecimal admission = scale2(req.getAdmissionAmount());
        if (admission.compareTo(finalAmount) > 0) {
            throw new ConflictException("Admission amount cannot exceed final amount.");
        }

        // Find existing fee for student+course (optional check)
        // Optionally enforce one active fee per student/course
        // if (studentFeeRepository.existsByStudentIdAndCourseIdAndStatus(...)) { throw ... }

        StudentFee fee = StudentFee.builder()
                .feeCode(generateFeeCode())
                .studentCode(req.getStudentCode())
                .courseCode(req.getCourseCode())
                .originalAmount(original)
                .discountAmount(discount)
                .finalAmount(finalAmount)
                .admissionAmount(admission)
                .pendingAmount(finalAmount.subtract(admission))
                .installmentMode(req.getInstallmentMode())
                .installmentCount(req.getInstallmentCount())
                .status("ACTIVE")
                .createdAt(Instant.now())
                .createdBy(actorId())
                .createdByCode(actorCode())
                .build();

        StudentFee saved = studentFeeRepository.save(fee);

        // If admission > 0, create a payment transaction for admission (no installment)
        if (admission.compareTo(BigDecimal.ZERO) > 0) {
            PaymentTransaction tx = PaymentTransaction.builder()
                    .studentFeeId(saved.getId())
                    .installmentId(null)
                    .amount(admission)
                    .paymentMode("ADMISSION")
                    .txReference("ADMISSION")
                    .collectedBy(actorId())
                    .collectedByCode(actorCode())
                    .createdAt(Instant.now())
                    .build();
            paymentTransactionRepository.save(tx);
        }

        // If installmentMode == AUTO and installmentCount provided -> create installments
        if ("AUTO".equalsIgnoreCase(req.getInstallmentMode()) && req.getInstallmentCount() != null && req.getInstallmentCount() > 0) {
            // Create auto plan using InstallmentService responsibilities here for simplicity
            BigDecimal pending = saved.getPendingAmount();
            int count = req.getInstallmentCount();
            createAutoInstallmentsInternal(saved, count, req.getFirstDueDate());
        }

        return toDtoWithInstallments(saved);
    }

    private String generateFeeCode() {
        // Simple generator: FEE-{timestamp}-{random}
        return "FEE-" + Instant.now().toEpochMilli();
    }

    private void createAutoInstallmentsInternal(StudentFee fee, int count, String firstDueDateIso) {
        BigDecimal pending = scale2(fee.getPendingAmount());
        if (pending.compareTo(BigDecimal.ZERO) <= 0) return;

        BigDecimal base = pending.divide(BigDecimal.valueOf(count), 2, RoundingMode.DOWN);
        BigDecimal totalBase = base.multiply(BigDecimal.valueOf(count));
        BigDecimal remainder = pending.subtract(totalBase).setScale(2, RoundingMode.HALF_UP);

        LocalDate firstDue = firstDueDateIso == null ? LocalDate.now().plusMonths(1) : LocalDate.parse(firstDueDateIso);

        List<Installment> created = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            BigDecimal amt = base;
            if (i == count) {
                amt = amt.add(remainder);
            }
            Installment ins = Installment.builder()
                    .studentFee(fee)
                    .number(i)
                    .amount(amt)
                    .dueDate(firstDue.plusMonths(i - 1))
                    .paid(false)
                    .paidAmount(BigDecimal.ZERO)
                    .createdAt(Instant.now())
                    .build();
            created.add(ins);
        }
        fee.setInstallmentCount(count);
        fee.setInstallmentMode("AUTO");
        fee.getInstallments().addAll(created);
        studentFeeRepository.save(fee); // cascade will persist installments
    }

    @Override
    @Transactional(readOnly = true)
    public StudentFeeDto getByFeeCode(String feeCode) {
        StudentFee fee = studentFeeRepository.findByFeeCode(feeCode)
                .orElseThrow(() -> new NotFoundException("Fee not found"));
        return toDtoWithInstallments(fee);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentFeeDto getByStudentCode(String studentCode) {
        StudentFee fee = studentFeeRepository.findByStudentCode(studentCode)
                .orElseThrow(() -> new NotFoundException("Fee not found"));
        return toDtoWithInstallments(fee);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentFeeDto> list(String courseCode, String status, Pageable pageable) {
        Page<StudentFee> page = studentFeeRepository.findByCourseCodeAndStatus(courseCode, status, pageable);
        return page.map(this::toDtoWithInstallments);
    }

    @Override
    @Transactional
    public void cancelFee(String feeCode) {
        StudentFee fee = studentFeeRepository.findByFeeCode(feeCode)
                .orElseThrow(() -> new NotFoundException("Fee not found"));
        fee.setStatus("CANCELLED");
        fee.setUpdatedAt(Instant.now());
        studentFeeRepository.save(fee);
    }

    private StudentFeeDto toDtoWithInstallments(StudentFee fee) {
        // eagerly fetch installments list
        List<InstallmentDto> list = fee.getInstallments().stream()
                .sorted(Comparator.comparing(Installment::getNumber))
                .map(ins -> InstallmentDto.builder()
                        .number(ins.getNumber())
                        .amount(ins.getAmount())
                        .dueDate(ins.getDueDate())
                        .paid(ins.getPaid())
                        .paidAmount(ins.getPaidAmount())
                        .paidDate(ins.getPaidDate())
                        .collectedByCode(ins.getCollectedByCode())
                        .build())
                .collect(Collectors.toList());

        // summary
        BigDecimal totalPaid = fee.getOriginalAmount()
                .subtract(fee.getDiscountAmount())
                .subtract(fee.getPendingAmount())
                .setScale(2,  RoundingMode.HALF_UP);

        int paidCount = (int) fee.getInstallments().stream().filter(Installment::getPaid).count();
        int left = fee.getInstallments().size() - paidCount;
        LocalDate nextDueDate = fee.getInstallments().stream()
                .filter(i -> !i.getPaid())
                .map(Installment::getDueDate)
                .sorted()
                .findFirst()
                .orElse(null);

        BigDecimal nextDueAmount = fee.getInstallments().stream()
                .filter(i -> !i.getPaid())
                .map(Installment::getAmount)
                .findFirst()
                .orElse(BigDecimal.ZERO);

        FeeSummaryDto summary = FeeSummaryDto.builder()
                .totalPaid(totalPaid)
                .totalDue(fee.getPendingAmount())
                .installmentsPaid(paidCount)
                .installmentsLeft(left)
                .nextDueDate(nextDueDate)
                .nextDueAmount(nextDueAmount)
                .build();

        return StudentFeeDto.builder()
                .feeCode(fee.getFeeCode())
                .studentCode(fee.getStudentCode())
                .courseCode(fee.getCourseCode())
                .originalAmount(fee.getOriginalAmount())
                .discountAmount(fee.getDiscountAmount())
                .finalAmount(fee.getFinalAmount())
                .admissionAmount(fee.getAdmissionAmount())
                .pendingAmount(fee.getPendingAmount())
                .installmentCount(fee.getInstallmentCount())
                .installmentMode(fee.getInstallmentMode())
                .status(fee.getStatus())
                .installments(list)
                .summary(summary)
                .createdAt(fee.getCreatedAt())
                .createdByCode(fee.getCreatedByCode())
                .build();
    }
}
