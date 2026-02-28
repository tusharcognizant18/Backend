package com.cts.riskguard.payment.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequestDTO {

    // Status is ignored by service (always sets to "PAID"), so not required from client
    private String status;

    @NotBlank
    private String paymentMethod;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSX", lenient = OptBoolean.TRUE)
    private LocalDateTime paymentDate;

    @Valid
    @NotNull
    private PaymentDetailsRequestDTO paymentDetails;
}

