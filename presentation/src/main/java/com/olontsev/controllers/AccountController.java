package com.olontsev.controllers;

import com.olontsev.contracts.AccountService;
import com.olontsev.dto.AccountDto;
import com.olontsev.entities.Account;
import com.olontsev.entities.OperationEntity;
import com.olontsev.mapper.GlobalMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/accounts")
@Tag(name = "Account Management", description = "API for bank accounts")
public class AccountController {
    private final AccountService _accountService;
    private final GlobalMapper _mapper;

    public AccountController(AccountService accountService, GlobalMapper mapper) {
        _accountService = accountService;
        _mapper = mapper;
    }

    @Operation(summary = "Create a new account")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PostMapping
    public ResponseEntity<Long> createAccount(@RequestParam String login) {
        Long id = _accountService.createAccount(login);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }

    @Operation(summary = "Get account balance")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Balance checked"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @GetMapping("/{id}/")
    public ResponseEntity<BigDecimal> getAccountBalance(@PathVariable Long id) {
        BigDecimal balance = _accountService.checkBalance(id);
        return ResponseEntity.ok(balance);
    }

    @Operation(summary = "Withdraw money")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Withdrawal successful"),
            @ApiResponse(responseCode = "400", description = "Insufficient funds or invalid amount"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @PostMapping("/{id}/withdraw")
    public ResponseEntity<BigDecimal> withdraw(@PathVariable Long id, @RequestParam BigDecimal amount) {
        BigDecimal newBalance = _accountService.withdraw(id, amount);
        return ResponseEntity.ok(newBalance);
    }

    @Operation(summary = "Deposit money")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Deposit successful"),
            @ApiResponse(responseCode = "400", description = "Invalid amount"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @PostMapping("/{id}/topup")
    public ResponseEntity<BigDecimal> topup(@PathVariable Long id, @RequestParam BigDecimal amount) {
        BigDecimal newBalance = _accountService.topup(id, amount);
        return ResponseEntity.ok(newBalance);
    }

    @Operation(summary = "Transfer money")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transfer successful"),
            @ApiResponse(responseCode = "400", description = "Insufficient funds or invalid data"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @PostMapping("/{id}/transfer/{recieverId}")
    public ResponseEntity<Void> transfer(@PathVariable Long id,
                                         @PathVariable Long recieverId, @RequestParam BigDecimal amount) {
        _accountService.transfer(id, recieverId, amount);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Get account operations")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operations retrieved"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @GetMapping("/{id}/operations")
    public ResponseEntity<List<OperationEntity>> getOperations(@PathVariable Long id) {
        List<OperationEntity> operations = _accountService.getOperations(id);
        return ResponseEntity.ok(operations);
    }


    @Operation(summary = "Get accounts by user id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Accounts retrieved")
    })
    @GetMapping("/user/{login}")
    public ResponseEntity<List<AccountDto>> getUserAccounts(@PathVariable String login) {
        List<AccountDto> accounts = _accountService.getAccounts(login).stream().map(_mapper::accountToDto).collect(Collectors.toList());
        return ResponseEntity.ok(accounts);
    }

    @Operation(summary = "Get all accounts")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Accounts retrieved")
    })
    @GetMapping
    public ResponseEntity<List<AccountDto>> getAllAccounts() {
        List<AccountDto> accounts = _accountService.getAllAccounts().stream().map(_mapper::accountToDto).collect(Collectors.toList());
        return ResponseEntity.ok(accounts);
    }

    @Operation(summary = "Get all operations with optional filters")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operations retrieved")
    })
    @GetMapping("/operations")
    public ResponseEntity<List<OperationEntity>> getOperations(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long accountId) {
        List<OperationEntity> operations = _accountService.getOperationsFiltered(type, accountId);
        return ResponseEntity.ok(operations);
    }
}