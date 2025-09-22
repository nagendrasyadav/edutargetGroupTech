package com.edutarget.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payment_transaction", indexes = {
        @Index(name = "idx_payment_feeid", columnList = "student_fee_id"),
        @Index(name = "idx_payment_collector", columnList = "collected_by")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_fee_id")
    private Long studentFeeId;

    @Column(name = "installment_id")
    private Long installmentId;

    @Column(name = "amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "payment_mode", length = 50)
    private String paymentMode;

    @Column(name = "tx_reference", length = 200)
    private String txReference;

    @Column(name = "collected_by")
    private Long collectedBy;

    @Column(name = "collected_by_code", length = 80)
    private String collectedByCode;

    @Builder.Default
    @Column(name = "created_at", updatable = false)
    private Instant createdAt = Instant.now();
}
