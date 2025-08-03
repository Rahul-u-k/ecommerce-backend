package com.example.repo;

import com.example.model.Order;
import com.example.model.User;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
	 List<Order> findByUser(User user);
}
