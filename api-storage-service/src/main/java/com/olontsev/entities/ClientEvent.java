package com.olontsev.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "client_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String clientId;

    @Column(columnDefinition = "TEXT")
    private String jsonEvents;
}
