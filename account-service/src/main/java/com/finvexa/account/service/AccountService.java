package com.finvexa.account.service;

import com.finvexa.account.dto.AccountResponse;
import com.finvexa.account.dto.CreateAccountRequest;
import com.finvexa.account.entity.Account;
import com.finvexa.account.enums.AccountStatus;
import com.finvexa.account.exception.AccountNotFoundException;
import com.finvexa.account.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository repository;

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        log.info("Creating new {} account for holder: {}", request.getAccountType(), request.getAccountHolderName());
        Account account = Account.builder()
                .accountHolderName(request.getAccountHolderName())
                .balance(request.getBalance())
                .accountType(request.getAccountType())
                .status(request.getStatus() != null ? request.getStatus() : AccountStatus.ACTIVE)
                .build();

        Account saved = repository.save(account);
        log.info("Account created successfully with ID: {}", saved.getAccountId());
        return AccountResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long id) {
        log.info("Fetching account details for ID: {}", id);
        Account account = repository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        return AccountResponse.fromEntity(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {
        return repository.findAll().stream()
                .map(AccountResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public BigDecimal getBalance(Long id) {
        return getAccount(id).getBalance();
    }

    @Transactional
    public AccountResponse updateStatus(Long id, AccountStatus status) {
        log.info("Updating status for account ID: {} to {}", id, status);
        Account account = repository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        account.setStatus(status);
        return AccountResponse.fromEntity(repository.save(account));
    }
}
