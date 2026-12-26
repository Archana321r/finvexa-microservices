package com.finvexa.transaction.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AccountDto {
    private Long accountId;
    private String accountHolderName;
    private BigDecimal balance;
    private String accountType;
    private String status;
}