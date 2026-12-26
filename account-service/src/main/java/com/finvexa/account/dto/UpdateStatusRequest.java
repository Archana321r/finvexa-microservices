package com.finvexa.account.dto;

import com.finvexa.account.enums.AccountStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStatusRequest {
    @NotNull(message = "Status is required (ACTIVE or BLOCKED)")
    private AccountStatus status;
}
