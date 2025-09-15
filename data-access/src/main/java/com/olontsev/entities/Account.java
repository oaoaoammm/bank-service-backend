package com.olontsev.entities;

import jakarta.persistence.*;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name="accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Setter
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Setter
    @Column(nullable = false, length = 50)
    private String login;

    public Account(long id, BigDecimal balance, String login) {
        this.id = id;
        this.balance = balance;
        this.login = login;
    }

    public Account() {

    }

    public Long getId() {
        return id;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getLogin() {
        return login;
    }

}