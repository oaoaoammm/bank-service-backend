package com.olontsev.controllers;

import com.olontsev.dto.AdminDto;
import com.olontsev.dto.UserDto;
import com.olontsev.services.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService _adminService;

    public AdminController(AdminService adminService) {
        _adminService = adminService;
    }

    @PostMapping("/users")
    public ResponseEntity<String> createUser(@RequestBody UserDto request) {
        return _adminService.createUser(request);
    }

    @PostMapping("/admins")
    public ResponseEntity<String> createAdmin(@RequestBody AdminDto request) {
        return _adminService.createAdmin(request);
    }

    @GetMapping("/users")
    public ResponseEntity<String> getAllUsers(
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String hairColor) {
        return _adminService.getAllUsers(gender, hairColor);
    }

    @GetMapping("/users/{userLogin}")
    public ResponseEntity<String> getUserByLogin(@PathVariable String userLogin) {
        return _adminService.getUserByLogin(userLogin);
    }

    @GetMapping("/accounts")
    public ResponseEntity<String> getAllAccounts() {
        return _adminService.getAllAccounts();
    }

    @GetMapping("/users/{userLogin}/accounts")
    public ResponseEntity<String> getUserAccounts(@PathVariable String userLogin) {
        return _adminService.getUserAccounts(userLogin);
    }

    @GetMapping("/accounts/{accountId}")
    public ResponseEntity<String> getAccountWithOperations(@PathVariable Long accountId) {
        return _adminService.getAccountWithOperations(accountId);
    }
}