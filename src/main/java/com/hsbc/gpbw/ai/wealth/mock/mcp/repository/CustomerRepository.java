package com.hsbc.gpbw.ai.wealth.mock.mcp.repository;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCustomerNumber(String customerNumber);
}
