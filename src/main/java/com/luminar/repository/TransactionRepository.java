package com.luminar.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.luminar.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findBySenderIdOrReceiverId(Long senderId, Long receiverId);
}