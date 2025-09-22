package com.edutarget.service.contract;

import com.edutarget.dto.PaymentRequest;
import com.edutarget.dto.PaymentTransactionDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PaymentService {
    PaymentTransactionDto recordPayment(Long feeId, Long installmentId, PaymentRequest req);
    Page<PaymentTransactionDto> listPayments(Long collectorId, Pageable pageable);
}
