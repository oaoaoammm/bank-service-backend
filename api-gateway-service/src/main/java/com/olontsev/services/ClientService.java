package com.olontsev.services;

import com.olontsev.dto.UserDto;
import com.olontsev.dto.AccountDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;


@Service
public class ClientService {
    @Value("${gateway.account-service-url}")
    private String accountServiceUrl;

    @Value("${gateway.user-service-url}")
    private String userServiceUrl;

    private final RestTemplate _restTemplate;

    public ClientService(RestTemplate restTemplate) {
        _restTemplate = restTemplate;
    }

    public ResponseEntity<String> createAccount(Authentication auth) {
        String url = accountServiceUrl + "?login=" + auth.getName();
        System.out.println(url);
        return _restTemplate.postForEntity(url, null, String.class);
    }

    public ResponseEntity<UserDto> getUserInfo(Authentication auth) {
        String url = userServiceUrl + "/" + auth.getName();
        return _restTemplate.getForEntity(url, UserDto.class);
    }

    public ResponseEntity<String> getAccounts(Authentication auth) {
        String url = accountServiceUrl + "/user/" + auth.getName();
        return _restTemplate.getForEntity(url, String.class);
    }

    public ResponseEntity<String> getAccountById(Long accountId, Authentication auth) {
        String url = accountServiceUrl + "/" + accountId + "/";
        return _restTemplate.getForEntity(url, String.class);
    }

    public ResponseEntity<String> addFriend(String friendLogin, Authentication auth) {
        String url = userServiceUrl + "/friends/" + auth.getName() + "/add/" + friendLogin;
        return _restTemplate.postForEntity(url, null, String.class);
    }

    public ResponseEntity<Void> removeFriend(String friendLogin, Authentication auth) {
        String url = userServiceUrl + "/friends/" + auth.getName() + "/remove/" + friendLogin;
        _restTemplate.delete(url);
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<BigDecimal> deposit(Long accountId, BigDecimal amount, Authentication auth) {
        String url = accountServiceUrl + "/" + accountId + "/topup?amount=" + amount;
        return _restTemplate.postForEntity(url, null, BigDecimal.class);
    }

    public ResponseEntity<BigDecimal> withdraw(Long accountId, BigDecimal amount, Authentication auth) {
        String url = accountServiceUrl + "/" + accountId + "/withdraw?amount=" + amount;
        return _restTemplate.postForEntity(url, null, BigDecimal.class);
    }

    public ResponseEntity<String> transfer(Long accountId, Long receiverId, BigDecimal amount, Authentication auth) {
        String url = accountServiceUrl + "/" + accountId + "/transfer/" + receiverId + "?amount=" + amount;
        _restTemplate.postForEntity(url, null, Void.class);
        return ResponseEntity.ok().build();
    }
}
