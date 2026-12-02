package com.exam.accountservice.repository;

import com.exam.accountservice.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /** Emails are stored lower-cased, so this lookup uses the unique index on customer_email. */
    boolean existsByCustomerEmail(String customerEmail);
}
