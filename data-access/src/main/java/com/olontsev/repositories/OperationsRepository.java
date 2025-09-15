package com.olontsev.repositories;

import com.olontsev.entities.Account;
import com.olontsev.entities.OperationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OperationsRepository extends JpaRepository<OperationEntity, Long> {
    Optional<List<OperationEntity>> findAllByAccount(Account account);
}
