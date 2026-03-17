package com.sg.threedsecure.webauth.repository;

import com.sg.threedsecure.webauth.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByCardNumber(String cardNumber);
    Optional<User> findByEmail(String email);
    Optional<User> findByCardNumberAndBank(String cardNumber, String bank);
}
