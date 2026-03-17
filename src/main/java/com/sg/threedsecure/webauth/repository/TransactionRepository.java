package com.sg.threedsecure.webauth.repository;

import com.sg.threedsecure.webauth.model.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByParesId(String paresId);
    Optional<Transaction> findByCardNumberAndParesId(String cardNumber, String paresId);
}
