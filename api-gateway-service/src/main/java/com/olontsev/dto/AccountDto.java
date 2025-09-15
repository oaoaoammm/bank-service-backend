package com.olontsev.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class AccountDto {
    private Long id;
    private BigDecimal balance;
    private String login;
}
