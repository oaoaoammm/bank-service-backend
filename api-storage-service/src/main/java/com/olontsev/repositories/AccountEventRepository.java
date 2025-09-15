package com.olontsev.repositories;

import com.olontsev.entities.AccountEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountEventRepository extends JpaRepository<AccountEvent, Long> {
}
