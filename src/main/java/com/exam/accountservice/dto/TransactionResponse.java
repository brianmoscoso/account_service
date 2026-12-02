package com.exam.accountservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Standard response body. {@code customerNumber} is only present on success.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"customerNumber", "transactionStatusCode", "transactionStatusDescription"})
public class TransactionResponse {

    private final Long customerNumber;
    private final int transactionStatusCode;
    private final String transactionStatusDescription;

    private TransactionResponse(Long customerNumber, int transactionStatusCode, String transactionStatusDescription) {
        this.customerNumber = customerNumber;
        this.transactionStatusCode = transactionStatusCode;
        this.transactionStatusDescription = transactionStatusDescription;
    }

    public static TransactionResponse success(Long customerNumber, int statusCode, String description) {
        return new TransactionResponse(customerNumber, statusCode, description);
    }

    public static TransactionResponse failure(int statusCode, String description) {
        return new TransactionResponse(null, statusCode, description);
    }

    public Long getCustomerNumber() {
        return customerNumber;
    }

    public int getTransactionStatusCode() {
        return transactionStatusCode;
    }

    public String getTransactionStatusDescription() {
        return transactionStatusDescription;
    }
}
