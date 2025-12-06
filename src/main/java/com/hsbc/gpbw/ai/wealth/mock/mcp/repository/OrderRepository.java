package com.hsbc.gpbw.ai.wealth.mock.mcp.repository;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomer_CustomerNumberOrderByCreatedAtDesc(String customerNumber);

    Optional<Order> findByIdAndCustomer_CustomerNumber(Long id, String customerNumber);
}
