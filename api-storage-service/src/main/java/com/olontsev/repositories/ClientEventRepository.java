package com.olontsev.repositories;

import com.olontsev.entities.ClientEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientEventRepository extends JpaRepository<ClientEvent, Long> {
}
