package com.webprogramming.restapi.repository;

import com.webprogramming.restapi.entity.OfflineTransaction;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OfflineTransactionRepository extends CrudRepository<OfflineTransaction, Long> {
}
