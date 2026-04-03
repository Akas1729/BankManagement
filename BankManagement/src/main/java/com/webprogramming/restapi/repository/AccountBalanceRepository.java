package com.webprogramming.restapi.repository;

import com.webprogramming.restapi.entity.AccountBalance;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountBalanceRepository extends CrudRepository<AccountBalance, Long> {

    Optional<AccountBalance> findByAccountNo(String accountNo);
}
