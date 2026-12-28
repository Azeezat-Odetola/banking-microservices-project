package com.azeezat.transaction.service.controller;

import com.azeezat.transaction.service.dto.DepositRequest;
import com.azeezat.transaction.service.dto.WithdrawalRequest;
import com.azeezat.transaction.service.dto.TransferRequest;
import com.azeezat.transaction.service.dto.TransactionResponse;
import com.azeezat.transaction.service.service.TransactionService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestParam;


import com.azeezat.transaction.service.entity.TransactionType;
import com.azeezat.transaction.service.entity.TransactionStatus;



@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            @Valid @RequestBody DepositRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(transactionService.deposit(request));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            @Valid @RequestBody WithdrawalRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(transactionService.withdraw(request));
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(
            @Valid @RequestBody TransferRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(transactionService.transfer(request));
    }

    @GetMapping("/{reference}")
    public ResponseEntity<TransactionResponse> getTransaction(
            @PathVariable String reference) {

        return ResponseEntity.ok(
                transactionService.getTransactionByReference(reference)
        );
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<Page<TransactionResponse>> getAccountTransactions(
            @PathVariable Long accountId,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) TransactionStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be non-negative and size must be between 1 and 100"
            );
        }

        return ResponseEntity.ok(
                transactionService.getAccountTransactions(
                        accountId,
                        type,
                        status,
                        page,
                        size
                )
        );
    }

}