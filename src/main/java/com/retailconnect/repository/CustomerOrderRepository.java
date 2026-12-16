
package com.retailconnect.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.retailconnect.entity.CustomerOrder;

public interface CustomerOrderRepository
		extends JpaRepository<CustomerOrder, Long> {

	// Get all orders of a particular customer
	List<CustomerOrder> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

	// Get a particular order belonging to a particular customer
	Optional<CustomerOrder> findByIdAndCustomerId(Long id, Long customerId);

}
