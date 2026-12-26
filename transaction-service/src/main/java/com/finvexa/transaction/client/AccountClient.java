package com.finvexa.transaction.client;

import com.finvexa.transaction.dto.AccountDto;
import com.finvexa.transaction.exception.AccountServiceUnavailableException;
import com.finvexa.transaction.exception.TransactionValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountClient {

    private final RestClient accountRestClient;

    public AccountDto getAccountById(Long accountId) {
        String correlationId = MDC.get("correlationId");
        log.info("Calling Account Service for account ID: {}", accountId);

        try {
            return accountRestClient.get()
                    .uri("/accounts/{id}", accountId)
                    .header("X-Correlation-ID", correlationId != null ? correlationId : "")
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (req, res) -> {
                        throw new TransactionValidationException("Account does not exist with ID: " + accountId);
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        throw new AccountServiceUnavailableException("Account Service returned server error");
                    })
                    .body(AccountDto.class);
        } catch (ResourceAccessException ex) {
            log.error("Account Service is unreachable: {}", ex.getMessage());
            throw new AccountServiceUnavailableException("Account Service is currently unavailable. Please try again later.");
        }






    }
}
