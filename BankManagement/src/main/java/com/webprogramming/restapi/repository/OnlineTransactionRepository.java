package com.webprogramming.restapi.repository;

import com.webprogramming.restapi.entity.OnlineTransaction;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OnlineTransactionRepository extends CrudRepository<OnlineTransaction, Long> {
}
