package com.billing.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.billing.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByFullNameContainingIgnoreCase(String fullName);

    List<Customer> findByMobileNumberContaining(String mobileNumber);
}