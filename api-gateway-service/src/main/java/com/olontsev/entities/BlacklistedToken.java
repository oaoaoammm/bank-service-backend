package com.olontsev.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "blacklisted_tokens")
public class BlacklistedToken {
    @Id
    @Column(unique = true, nullable = false)
    private String token;

    public BlacklistedToken(String token) {
        this.token = token;
    }

    public BlacklistedToken() {

    }
}
