package com.exam.badwalletapi.repository;

import com.exam.badwalletapi.entity.Transaction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByWalletPhoneNumberOrderByDateDesc(String phoneNumber);
}
