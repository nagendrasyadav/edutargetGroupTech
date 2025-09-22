package com.edutarget.service.impl;

import com.edutarget.dto.PaymentTransactionDto;
import com.edutarget.entity.PaymentTransaction;
import com.edutarget.repository.PaymentTransactionRepository;
import com.edutarget.service.contract.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentTransactionRepository paymentTransactionRepository;

    @Override
    public PaymentTransactionDto recordPayment(Long feeId, Long installmentId, com.edutarget.dto.PaymentRequest req) {
        // For completeness, but primary recording happens in InstallmentServiceImpl
        PaymentTransaction tx = PaymentTransaction.builder()
                .studentFeeId(feeId)
                .installmentId(installmentId)
                .amount(req.getAmount())
                .paymentMode(req.getPaymentMode())
                .txReference(req.getTxReference())
                .createdAt(java.time.Instant.now())
                .build();
        tx = paymentTransactionRepository.save(tx);
        return PaymentTransactionDto.builder()
                .id(tx.getId())
                .installmentId(tx.getInstallmentId())
                .amount(tx.getAmount())
                .paymentMode(tx.getPaymentMode())
                .txReference(tx.getTxReference())
                .collectedByCode(tx.getCollectedByCode())
                .createdAt(tx.getCreatedAt())
                .build();
    }

    @Override
    public Page<PaymentTransactionDto> listPayments(Long collectorId, Pageable pageable) {
        Page<PaymentTransaction> page = paymentTransactionRepository.findByCollectedBy(collectorId, pageable);
        return page.map(tx -> PaymentTransactionDto.builder()
                .id(tx.getId())
                .installmentId(tx.getInstallmentId())
                .amount(tx.getAmount())
                .paymentMode(tx.getPaymentMode())
                .txReference(tx.getTxReference())
                .collectedByCode(tx.getCollectedByCode())
                .createdAt(tx.getCreatedAt())
                .build());
    }
}
