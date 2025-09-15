package com.olontsev.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "account_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String accountId;

    @Column(columnDefinition = "TEXT")
    private String jsonEvents;
}