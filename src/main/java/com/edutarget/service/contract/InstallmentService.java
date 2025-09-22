package com.edutarget.service.contract;

import com.edutarget.dto.*;

import java.util.List;

public interface InstallmentService {
    List<InstallmentDto> getInstallments(String feeCode);
    void createManualInstallments(String feeCode, CreateInstallmentsRequest req);
    void createAutoInstallments(String feeCode, AutoInstallRequest req);
    InstallmentDto payInstallment(String feeCode, Integer number, PaymentRequest req);
    ApplyPaymentResultDto applyPaymentToNext(String feeCode, PaymentRequest req);
}
