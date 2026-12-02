package com.exam.accountservice.entity;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer master data. A customer can own one or more accounts (normalized: account data
 * lives in its own table instead of being repeated per customer row).
 */
@Entity
@Table(name = "customer",
        uniqueConstraints = @UniqueConstraint(name = "uk_customer_email", columnNames = "customer_email"))
public class Customer {

    /** 8-digit customer number, starting at 10000000. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "customer_number_seq")
    @SequenceGenerator(name = "customer_number_seq", sequenceName = "customer_number_seq",
            initialValue = 10000000, allocationSize = 1)
    @Column(name = "customer_number")
    private Long customerNumber;

    @Column(name = "customer_name", length = 50, nullable = false)
    private String customerName;

    @Column(name = "customer_mobile", length = 20, nullable = false)
    private String customerMobile;

    @Column(name = "customer_email", length = 50, nullable = false)
    private String customerEmail;

    @Column(name = "address1", length = 100, nullable = false)
    private String address1;

    @Column(name = "address2", length = 100)
    private String address2;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Account> accounts = new ArrayList<>();

    public void addAccount(Account account) {
        accounts.add(account);
        account.setCustomer(this);
    }

    public Long getCustomerNumber() {
        return customerNumber;
    }

    public void setCustomerNumber(Long customerNumber) {
        this.customerNumber = customerNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerMobile() {
        return customerMobile;
    }

    public void setCustomerMobile(String customerMobile) {
        this.customerMobile = customerMobile;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getAddress1() {
        return address1;
    }

    public void setAddress1(String address1) {
        this.address1 = address1;
    }

    public String getAddress2() {
        return address2;
    }

    public void setAddress2(String address2) {
        this.address2 = address2;
    }

    public List<Account> getAccounts() {
        return accounts;
    }
}
