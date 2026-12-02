package com.exam.accountservice;

import com.exam.accountservice.entity.AccountType;
import com.exam.accountservice.entity.Customer;
import com.exam.accountservice.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end test through the full Spring context and the H2 database.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AccountApiIntegrationTest {

    private static final String BODY = "{"
            + "\"customerName\":\"Test\","
            + "\"customerMobile\":\"09081234567\","
            + "\"customerEmail\":\"Test12345@gmail.com\","
            + "\"address1\":\"test\","
            + "\"address2\":\"test\","
            + "\"accountType\":\"C\"}";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @BeforeEach
    void cleanDatabase() {
        customerRepository.deleteAll();
    }

    @Test
    void createAccount_savesCustomerAndAccount_thenRejectsDuplicateEmail() throws Exception {
        mockMvc.perform(post("/api/v1/account").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerNumber").isNumber())
                .andExpect(jsonPath("$.transactionStatusDescription").value("Customer account created"));

        transactionTemplate.executeWithoutResult(tx -> {
            assertThat(customerRepository.findAll()).hasSize(1);
            Customer saved = customerRepository.findAll().get(0);
            assertThat(saved.getCustomerNumber()).isBetween(10000000L, 99999999L);
            assertThat(saved.getCustomerEmail()).isEqualTo("test12345@gmail.com");
            assertThat(saved.getAccounts()).extracting("accountType").containsExactly(AccountType.C);
        });

        mockMvc.perform(post("/api/v1/account").contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("Test12345@gmail.com", "TEST12345@GMAIL.COM")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.transactionStatusDescription").value("Email already exists"));
    }
}
