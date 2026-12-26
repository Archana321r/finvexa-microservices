package com.finvexa.transaction.service;

import com.finvexa.transaction.client.AccountClient;
import com.finvexa.transaction.dto.AccountDto;
import com.finvexa.transaction.dto.CreateTransactionRequest;
import com.finvexa.transaction.dto.TransactionResponse;
import com.finvexa.transaction.entity.Transaction;
import com.finvexa.transaction.enums.TransactionStatus;
import com.finvexa.transaction.enums.TransactionType;
import com.finvexa.transaction.exception.TransactionValidationException;
import com.finvexa.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository repository;
    private final AccountClient accountClient;

    @Transactional
    public TransactionResponse createTransaction(CreateTransactionRequest request) {
        log.info("Processing {} transaction of {} for account ID: {}",
                request.getTransactionType(), request.getAmount(), request.getAccountId());

        AccountDto account = accountClient.getAccountById(request.getAccountId());

        if (!"ACTIVE".equalsIgnoreCase(account.getStatus())) {
            log.warn("Rejected transaction: Account {} status is {}", account.getAccountId(), account.getStatus());
            throw new TransactionValidationException(
                    "Transaction rejected: Account " + account.getAccountId() + " is " + account.getStatus());
        }

        if (request.getTransactionType() == TransactionType.DEBIT
                && account.getBalance().compareTo(request.getAmount()) < 0) {
            log.warn("Rejected DEBIT: Account {} balance ({}) < requested amount ({})",
                    account.getAccountId(), account.getBalance(), request.getAmount());
            throw new TransactionValidationException(
                    "Insufficient balance for DEBIT. Available: " + account.getBalance()
                            + ", Requested: " + request.getAmount());
        }

        Transaction transaction = Transaction.builder()
                .accountId(request.getAccountId())
                .amount(request.getAmount())
                .transactionType(request.getTransactionType())
                .status(TransactionStatus.SUCCESS)
                .build();

        Transaction saved = repository.save(transaction);
        log.info("Transaction recorded successfully with ID: {}", saved.getTransactionId());
        return TransactionResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public TransactionResponse getTransactionById(Long id) {
        log.info("Fetching transaction details for ID: {}", id);
        Transaction transaction = repository.findById(id)
                .orElseThrow(() -> new TransactionValidationException("Transaction not found with ID: " + id));
        return TransactionResponse.fromEntity(transaction);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByAccountId(Long accountId) {
        log.info("Fetching transaction history for account ID: {}", accountId);
        return repository.findByAccountIdOrderByTransactionDateDesc(accountId).stream()
                .map(TransactionResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions() {
        return repository.findAll().stream()
                .map(TransactionResponse::fromEntity)
                .toList();
    }
}