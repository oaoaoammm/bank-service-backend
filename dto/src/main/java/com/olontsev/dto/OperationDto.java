package com.olontsev.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class OperationDto {
    private Long id;

    private String accountLogin;

    private BigDecimal amount;

    private OperationTypeDto type;

    private Instant timestamp;
}