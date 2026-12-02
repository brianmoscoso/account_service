package com.exam.accountservice.service;

import com.exam.accountservice.dto.CreateAccountRequest;
import com.exam.accountservice.entity.Customer;

public interface AccountService {

    /**
     * Creates a new customer together with its first account.
     *
     * @return the persisted customer (with its generated customer number)
     * @throws com.exam.accountservice.exception.DuplicateEmailException if the email is already registered
     */
    Customer createAccount(CreateAccountRequest request);
}
