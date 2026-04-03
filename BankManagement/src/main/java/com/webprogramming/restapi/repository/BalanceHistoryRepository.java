package com.webprogramming.restapi.repository;

import com.webprogramming.restapi.entity.BalanceHistory;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BalanceHistoryRepository extends CrudRepository<BalanceHistory, Long> {

    List<BalanceHistory> findByAccountNo(String accountNo);
}
