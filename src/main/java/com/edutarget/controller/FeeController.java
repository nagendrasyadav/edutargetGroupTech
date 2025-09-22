package com.edutarget.controller;

import com.edutarget.api.ApiResponse;
import com.edutarget.dto.*;
import com.edutarget.entity.User;
import com.edutarget.exception.UserInactiveException;
import com.edutarget.service.contract.FeeService;
import com.edutarget.service.contract.InstallmentService;
import com.edutarget.service.contract.UserContextService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/fees")
@RequiredArgsConstructor
@Validated
public class FeeController {

    private static final Logger log = LoggerFactory.getLogger(FeeController.class);

    private final FeeService feeService;
    private final InstallmentService installmentService;
    private final UserContextService userContextService;

    @PostMapping
    public ResponseEntity<ApiResponse> createFee(@Valid @RequestBody CreateFeeRequest req) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        }
        User actor = actorOpt.get();
        if (actor.getStatus() != null && actor.getStatus().name().equalsIgnoreCase("SUSPENDED")) {
            throw new UserInactiveException("Your User ID is not active, please contact Admin");
        }
        StudentFeeDto dto = feeService.createFee(req);
        log.info("Fee created by {}: {}", actor.getUserCode(), dto.getFeeCode());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse("SUCCESS", 201, "Fee created", dto));
    }

    @GetMapping("/{feeCode}")
    public ResponseEntity<ApiResponse> getFee(@PathVariable String feeCode) {
        StudentFeeDto dto = feeService.getByFeeCode(feeCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Fee details", dto));
    }

    @GetMapping("/student/{studentCode}")
    public ResponseEntity<ApiResponse> getByStudent(@PathVariable String studentCode) {
        StudentFeeDto dto = feeService.getByStudentCode(studentCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Fee details", dto));
    }

    @PostMapping("/{feeCode}/installments/manual")
    public ResponseEntity<ApiResponse> createManualPlan(@PathVariable String feeCode, @Valid @RequestBody CreateInstallmentsRequest req) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        }
        installmentService.createManualInstallments(feeCode, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse("SUCCESS", 201, "Manual installment plan saved", null));
    }

    @PostMapping("/{feeCode}/installments/auto")
    public ResponseEntity<ApiResponse> createAutoPlan(@PathVariable String feeCode, @Valid @RequestBody AutoInstallRequest req) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        }
        installmentService.createAutoInstallments(feeCode, req);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Auto installment plan generated", null));
    }

    @GetMapping("/{feeCode}/installments")
    public ResponseEntity<ApiResponse> getInstallments(@PathVariable String feeCode) {
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Installments fetched", installmentService.getInstallments(feeCode)));
    }

    @PatchMapping("/{feeCode}/installments/{number}/pay")
    public ResponseEntity<ApiResponse> payInstallment(@PathVariable String feeCode, @PathVariable Integer number, @Valid @RequestBody PaymentRequest req) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        }
        InstallmentDto res = installmentService.payInstallment(feeCode, number, req);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Payment recorded", res));
    }

    @PostMapping("/{feeCode}/payments/apply-next")
    public ResponseEntity<ApiResponse> applyToNext(@PathVariable String feeCode, @Valid @RequestBody PaymentRequest req) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        }
        ApplyPaymentResultDto res = installmentService.applyPaymentToNext(feeCode, req);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Payment applied", res));
    }

    @GetMapping("/installments/overdue")
    public ResponseEntity<ApiResponse> listOverdue(@RequestParam(required = false) String before,
                                                   @RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "20") int size) {
        // For brevity: delegate to repository directly (you can add a service wrapper)
        LocalDate date = (before == null) ? LocalDate.now() : LocalDate.parse(before);
        PageRequest pageable = PageRequest.of(page, size);
        // repository call
        Page<com.edutarget.entity.Installment> p = installmentServicePageOverdue(date, pageable);
        // map to DTO
        Page<InstallmentDto> dtoPage = p.map(i -> InstallmentDto.builder()
                .number(i.getNumber())
                .amount(i.getAmount())
                .dueDate(i.getDueDate())
                .paid(i.getPaid())
                .paidAmount(i.getPaidAmount())
                .paidDate(i.getPaidDate())
                .collectedByCode(i.getCollectedByCode())
                .build());
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Overdue installments", dtoPage));
    }

    // small helper to call repo via service impl (keeps controller concise)
    private Page<com.edutarget.entity.Installment> installmentServicePageOverdue(LocalDate before, Pageable pageable) {
        // It's okay to call repository from controller in small projects, but ideally add a service method.
        // We'll reach into repository via an ad-hoc autowire — but to keep one-file per change, we will use the InstallmentRepository by looking it up from Spring context.
        // Instead of that complexity, let's call a static helper in InstallmentServiceImpl via a cast (safe if bean is our impl).
        if (installmentService instanceof com.edutarget.service.impl.InstallmentServiceImpl) {
            return ((com.edutarget.service.impl.InstallmentServiceImpl) installmentService).findOverdue(before, pageable);
        }
        throw new UnsupportedOperationException("Overdue listing not supported by current InstallmentService implementation");
    }
}
