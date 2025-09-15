package com.olontsev.contracts;

import com.olontsev.dto.AccountDto;
import com.olontsev.entities.Account;
import com.olontsev.entities.OperationEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public interface AccountService {
    Long createAccount(String login);

    BigDecimal withdraw(long accountId, BigDecimal amount);

    BigDecimal topup(long accountId, BigDecimal amount);

    void transfer(long senderId, long receiverId, BigDecimal amount);

    BigDecimal checkBalance(long accountId);

    List<OperationEntity> getOperations(long accountId);

    List<OperationEntity> getOperationsFiltered(String type, Long accountId);

    List<Account> getAccounts(String login);

    List<Account> getAllAccounts();
}