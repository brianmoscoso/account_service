package com.exam.accountservice.service;

import com.exam.accountservice.dto.CreateAccountRequest;
import com.exam.accountservice.entity.AccountType;
import com.exam.accountservice.entity.Customer;
import com.exam.accountservice.exception.DuplicateEmailException;
import com.exam.accountservice.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    @Test
    void createAccount_persistsCustomerWithAccount_andNormalizesInput() {
        CreateAccountRequest request = request(" Test ", "  Test12345@Gmail.com ", "   ");
        when(customerRepository.existsByCustomerEmail("test12345@gmail.com")).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer saved = invocation.getArgument(0);
            saved.setCustomerNumber(10000000L);
            return saved;
        });

        Customer result = accountService.createAccount(request);

        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(captor.capture());
        Customer saved = captor.getValue();
        assertThat(result.getCustomerNumber()).isEqualTo(10000000L);
        assertThat(saved.getCustomerName()).isEqualTo("Test");
        assertThat(saved.getCustomerEmail()).isEqualTo("test12345@gmail.com");
        assertThat(saved.getAddress2()).isNull();
        assertThat(saved.getAccounts()).hasSize(1);
        assertThat(saved.getAccounts().get(0).getAccountType()).isEqualTo(AccountType.S);
        assertThat(saved.getAccounts().get(0).getCustomer()).isSameAs(saved);
    }

    @Test
    void createAccount_throwsWhenEmailAlreadyExists() {
        CreateAccountRequest request = request("Test", "test12345@gmail.com", "test");
        when(customerRepository.existsByCustomerEmail("test12345@gmail.com")).thenReturn(true);

        assertThatThrownBy(() -> accountService.createAccount(request))
                .isInstanceOf(DuplicateEmailException.class);
        verify(customerRepository, never()).save(any());
    }

    private static CreateAccountRequest request(String name, String email, String address2) {
        CreateAccountRequest request = new CreateAccountRequest();
        request.setCustomerName(name);
        request.setCustomerMobile("09081234567");
        request.setCustomerEmail(email);
        request.setAddress1("test");
        request.setAddress2(address2);
        request.setAccountType(AccountType.S);
        return request;
    }
}
