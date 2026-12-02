package com.exam.accountservice.service;

import com.exam.accountservice.dto.CreateAccountRequest;
import com.exam.accountservice.entity.Account;
import com.exam.accountservice.entity.Customer;
import com.exam.accountservice.exception.DuplicateEmailException;
import com.exam.accountservice.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AccountServiceImpl implements AccountService {

    private final CustomerRepository customerRepository;

    public AccountServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    @Transactional
    public Customer createAccount(CreateAccountRequest request) {
        String email = request.getCustomerEmail().trim().toLowerCase(Locale.ROOT);
        if (customerRepository.existsByCustomerEmail(email)) {
            throw new DuplicateEmailException(email);
        }

        Customer customer = new Customer();
        customer.setCustomerName(request.getCustomerName().trim());
        customer.setCustomerMobile(request.getCustomerMobile().trim());
        customer.setCustomerEmail(email);
        customer.setAddress1(request.getAddress1().trim());
        customer.setAddress2(trimToNull(request.getAddress2()));
        customer.addAccount(new Account(request.getAccountType()));

        return customerRepository.save(customer);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
