package com.olontsev.controllers;

import com.olontsev.dto.UserDto;
import com.olontsev.services.ClientService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/client")
public class ClientController {

    private final ClientService _clientService;

    public ClientController(ClientService clientService) {
        _clientService = clientService;
    }

    @PostMapping("/accounts")
    public ResponseEntity<String> createAccount(Authentication auth) {
        return _clientService.createAccount(auth);
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> getUserInfo(Authentication auth) {
        return _clientService.getUserInfo(auth);
    }

    @GetMapping("/accounts")
    public ResponseEntity<String> getAccounts(Authentication auth) {
        return _clientService.getAccounts(auth);
    }

    @GetMapping("/accounts/{accountId}")
    public ResponseEntity<String> getAccountById(@PathVariable Long accountId, Authentication auth) {
        return _clientService.getAccountById(accountId, auth);
    }

    @PostMapping("/friends/{friendLogin}")
    public ResponseEntity<String> addFriend(@PathVariable String friendLogin, Authentication auth) {
        return _clientService.addFriend(friendLogin, auth);
    }

    @DeleteMapping("/friends/{friendLogin}")
    public ResponseEntity<Void> removeFriend(@PathVariable String friendLogin, Authentication auth) {
        return _clientService.removeFriend(friendLogin, auth);
    }

    @PostMapping("/accounts/{accountId}/deposit")
    public ResponseEntity<BigDecimal> deposit(@PathVariable Long accountId,
                                          @RequestBody BigDecimal amount,
                                          Authentication auth) {
        return _clientService.deposit(accountId, amount, auth);
    }

    @PostMapping("/accounts/{accountId}/withdraw")
    public ResponseEntity<BigDecimal> withdraw(@PathVariable Long accountId,
                                           @RequestBody BigDecimal amount,
                                           Authentication auth) {
        return _clientService.withdraw(accountId, amount, auth);
    }

    @PostMapping("/accounts/{accountId}/transfer/{receiverId}")
    public ResponseEntity<String> transfer(@PathVariable Long accountId,
                                           @PathVariable Long receiverId,
                                           @RequestBody BigDecimal amount,
                                           Authentication auth) {
        return _clientService.transfer(accountId, receiverId, amount, auth);
    }
}
