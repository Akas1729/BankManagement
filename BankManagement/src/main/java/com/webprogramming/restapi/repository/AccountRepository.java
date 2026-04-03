package com.webprogramming.restapi.repository;

import com.webprogramming.restapi.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, String> {
    Optional<Account> findByAccountNo(String accountNo);
    Optional<Account> findByAadharNo(String aadharNo);
    Optional<Account> findByPan(String pan);
}
