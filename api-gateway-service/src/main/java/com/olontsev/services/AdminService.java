package com.olontsev.services;

import com.olontsev.dto.AdminDto;
import com.olontsev.dto.UserDto;
import com.olontsev.entities.ERole;
import com.olontsev.entities.Role;
import com.olontsev.entities.User;
import com.olontsev.repositories.RoleRepository;
import com.olontsev.repositories.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class AdminService {

    @Value("${gateway.account-service-url}")
    private String accountServiceUrl;

    @Value("${gateway.user-service-url}")
    private String userServiceUrl;

    private final RestTemplate _restTemplate;
    private final UserRepository _userRepository;
    private final RoleRepository _roleRepository;
    private final PasswordEncoder _passwordEncoder;

    public AdminService(RestTemplate restTemplate, UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        _restTemplate = restTemplate;
        _userRepository = userRepository;
        _roleRepository = roleRepository;
        _passwordEncoder = passwordEncoder;
    }

    public ResponseEntity<String> createUser(UserDto request) {
        String url = userServiceUrl;
        _restTemplate.postForEntity(url, request, UserDto.class);
        User user = new User();
        user.setLogin(request.getLogin());
        Role role = _roleRepository.findByName(ERole.ROLE_CLIENT)
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setName(ERole.ROLE_CLIENT);
                    return _roleRepository.save(newRole);
                });
        user.setRoles(Set.of(role));
        user.setPincode(_passwordEncoder.encode(request.getPincode()));
        _userRepository.save(user);
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<String> createAdmin(AdminDto request) {
        User admin = new User();
        admin.setLogin(request.getLogin());
        admin.setPincode(_passwordEncoder.encode(request.getPincode()));
        Role role = _roleRepository.findByName(ERole.ROLE_ADMIN)
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setName(ERole.ROLE_ADMIN);
                    return _roleRepository.save(newRole);
                });
        admin.setRoles(Set.of(role));
        _userRepository.save(admin);
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<String> getAllUsers(String gender, String hairColor) {
        StringBuilder url = new StringBuilder(userServiceUrl);

        List<String> params = new ArrayList<>();
        if (gender != null) {
            params.add("male=" + ("male".equalsIgnoreCase(gender)));
        }
        if (hairColor != null) {
            params.add("hairColor=" + hairColor);
        }
        if (!params.isEmpty()) {
            url.append("?").append(String.join("&", params));
        }

        return _restTemplate.getForEntity(url.toString(), String.class);
    }

    public ResponseEntity<String> getUserByLogin(String userLogin) {
        String url = userServiceUrl + "/" + userLogin;
        return _restTemplate.getForEntity(url, String.class);
    }

    public ResponseEntity<String> getAllAccounts() {
        return _restTemplate.getForEntity(accountServiceUrl, String.class);
    }

    public ResponseEntity<String> getUserAccounts(String userLogin) {
        String url = accountServiceUrl + "/users/" + userLogin;
        return _restTemplate.getForEntity(url, String.class);
    }

    public ResponseEntity<String> getAccountWithOperations(Long accountId) {
        String url = accountServiceUrl + "/operations";
        if (accountId != null) {
            url += "?accountId=" + accountId;
        }
        return _restTemplate.getForEntity(url, String.class);
    }
}
