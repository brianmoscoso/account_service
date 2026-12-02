package com.exam.accountservice.controller;

import com.exam.accountservice.dto.CreateAccountRequest;
import com.exam.accountservice.entity.Customer;
import com.exam.accountservice.exception.DuplicateEmailException;
import com.exam.accountservice.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    private static final String URL = "/api/v1/account";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    @Test
    void createAccount_returns201WithCustomerNumber() throws Exception {
        Customer customer = new Customer();
        customer.setCustomerNumber(12345678L);
        when(accountService.createAccount(any(CreateAccountRequest.class))).thenReturn(customer);

        postJson(validBody())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerNumber").value(12345678))
                .andExpect(jsonPath("$.transactionStatusCode").value(201))
                .andExpect(jsonPath("$.transactionStatusDescription").value("Customer account created"));
    }

    @Test
    void createAccount_missingEmail_returns400() throws Exception {
        postJson(body("Test", "09081234567", null, "test", "S"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.customerNumber").doesNotExist())
                .andExpect(jsonPath("$.transactionStatusCode").value(400))
                .andExpect(jsonPath("$.transactionStatusDescription").value("Email is required field"));
        verify(accountService, never()).createAccount(any());
    }

    @Test
    void createAccount_invalidEmail_returns400() throws Exception {
        postJson(body("Test", "09081234567", "not-an-email", "test", "S"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusDescription").value("Email is not a valid email address"));
    }

    @Test
    void createAccount_missingAccountType_returns400() throws Exception {
        postJson(body("Test", "09081234567", "test12345@gmail.com", "test", null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusDescription").value("Account type is required field"));
    }

    @Test
    void createAccount_invalidAccountType_returns400() throws Exception {
        postJson(body("Test", "09081234567", "test12345@gmail.com", "test", "X"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusDescription")
                        .value("Account type is invalid. Allowed values: S (Savings), C (Checking)"));
    }

    @Test
    void createAccount_multipleMissingFields_reportsAllInFieldOrder() throws Exception {
        postJson(body(null, null, "test12345@gmail.com", null, "C"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusDescription")
                        .value("Customer name is required field, Customer mobile is required field, "
                                + "Address1 is required field"));
    }

    @Test
    void createAccount_nameTooLong_returns400() throws Exception {
        String longName = new String(new char[51]).replace('\0', 'a');
        postJson(body(longName, "09081234567", "test12345@gmail.com", "test", "S"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusDescription")
                        .value("Customer name must not exceed 50 characters"));
    }

    @Test
    void createAccount_malformedJson_returns400() throws Exception {
        postJson("{ not json")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusDescription").value("Malformed JSON request"));
    }

    @Test
    void createAccount_duplicateEmail_returns409() throws Exception {
        when(accountService.createAccount(any(CreateAccountRequest.class)))
                .thenThrow(new DuplicateEmailException("test12345@gmail.com"));

        postJson(validBody())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.transactionStatusCode").value(409))
                .andExpect(jsonPath("$.transactionStatusDescription").value("Email already exists"));
    }

    private ResultActions postJson(String json) throws Exception {
        return mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static String validBody() {
        return body("Test", "09081234567", "test12345@gmail.com", "test", "S");
    }

    private static String body(String name, String mobile, String email, String address1, String accountType) {
        StringBuilder json = new StringBuilder("{");
        appendField(json, "customerName", name);
        appendField(json, "customerMobile", mobile);
        appendField(json, "customerEmail", email);
        appendField(json, "address1", address1);
        appendField(json, "address2", "test");
        appendField(json, "accountType", accountType);
        if (json.charAt(json.length() - 1) == ',') {
            json.setLength(json.length() - 1);
        }
        return json.append('}').toString();
    }

    private static void appendField(StringBuilder json, String key, String value) {
        if (value != null) {
            json.append('"').append(key).append("\":\"").append(value).append("\",");
        }
    }
}
