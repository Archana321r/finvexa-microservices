package com.finvexa.account.dto;

import com.finvexa.account.entity.Account;
import com.finvexa.account.enums.AccountStatus;
import com.finvexa.account.enums.AccountType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class AccountResponse {
    private Long accountId;
    private String accountHolderName;
    private BigDecimal balance;
    private AccountType accountType;
    private AccountStatus status;
    private LocalDateTime createdAt;

   public static AccountResponse fromEntity(Account account){
       return AccountResponse.builder().accountId(account.getAccountId())
               .accountHolderName(account.getAccountHolderName())
               .balance(account.getBalance())
               .accountType(account.getAccountType())
               .status(account.getStatus())
               .createdAt(account.getCreatedAt())
               .build();
   }
}
