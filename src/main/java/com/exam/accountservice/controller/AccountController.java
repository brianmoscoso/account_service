package com.exam.accountservice.controller;

import com.exam.accountservice.dto.CreateAccountRequest;
import com.exam.accountservice.dto.TransactionResponse;
import com.exam.accountservice.entity.Customer;
import com.exam.accountservice.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/account")
public class AccountController {

    static final String ACCOUNT_CREATED = "Customer account created";

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TransactionResponse> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        Customer customer = accountService.createAccount(request);
        HttpStatus status = HttpStatus.CREATED;
        return ResponseEntity.status(status)
                .body(TransactionResponse.success(customer.getCustomerNumber(), status.value(), ACCOUNT_CREATED));
    }
}
