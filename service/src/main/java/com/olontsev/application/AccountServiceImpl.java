package com.olontsev.application;

import com.olontsev.dto.AccountDto;
import com.olontsev.exceptions.*;
import com.olontsev.repositories.AccountRepository;
import com.olontsev.contracts.AccountService;
import com.olontsev.entities.Account;
import com.olontsev.entities.OperationEntity;
import com.olontsev.entities.OperationType;
import com.olontsev.entities.User;
import com.olontsev.repositories.OperationsRepository;
import com.olontsev.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AccountServiceImpl implements AccountService {
    private final AccountRepository _accountRepository;
    private final UserRepository _userRepository;
    private final OperationsRepository _operationRepository;
    private final EventProducer _eventProducer;

    long currentFreeId = 1;

    public AccountServiceImpl(AccountRepository accountRepository,
                              UserRepository userRepository,
                              OperationsRepository operationsRepository, EventProducer eventProducer) {
        _accountRepository = accountRepository;
        _userRepository = userRepository;
        _operationRepository = operationsRepository;
        _eventProducer = eventProducer;
    }

    public Long createAccount(String login) {
        Account account = new Account();
        account.setBalance(BigDecimal.ZERO);
        Optional<User> user = _userRepository.getUserByLogin(login);
        if (user.isEmpty()) {
            throw new UserNotFoundException(login);
        }
        account.setLogin(login);
        _accountRepository.save(account);
        _eventProducer.sendAccountEvent(String.valueOf(account.getId()), account);
        return account.getId();
    }

    public BigDecimal withdraw(long accountId, BigDecimal amount) {
        Optional<Account> accountOpt = _accountRepository.getAccountById(accountId);
        if (accountOpt.isEmpty()) {
            throw new AccountNotFoundException(accountId);
        }
        if (accountOpt.orElseThrow().getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException();
        }
        Account account = accountOpt.get();
        OperationEntity operation = new OperationEntity();
        operation.setAmount(amount);
        operation.setType(OperationType.WithDrawal);
        operation.setTimestamp(Instant.now());
        operation.setAccount(account);

        account.setBalance(account.getBalance().subtract(amount));

        _operationRepository.save(operation);
        _accountRepository.save(account);
        _eventProducer.sendAccountEvent(String.valueOf(account.getId()), account);
        return account.getBalance();
    }

    public BigDecimal topup(long accountId, BigDecimal amount) {
        Optional<Account> account = _accountRepository.getAccountById(accountId);
        if (account.isEmpty()) {
            throw new AccountNotFoundException(accountId);
        }
        return getTopupResult(amount, account);
    }

    public BigDecimal topupWhenTransfering(long accountId, BigDecimal amount) {
        Optional<Account> account = _accountRepository.getAccountById(accountId);
        if (account.isEmpty()) {
            throw new AccountNotFoundException(accountId);
        }
        return getTopupResult(amount, account);
    }

    private BigDecimal getTopupResult(BigDecimal amount, Optional<Account> account) {
        OperationEntity operation = new OperationEntity();
        operation.setAmount(amount);
        operation.setType(OperationType.Deposit);
        operation.setTimestamp(Instant.now());
        operation.setAccount(account.get());

        account.get().setBalance(account.get().getBalance().add(amount));

        _operationRepository.save(operation);
        _accountRepository.save(account.get());
        _eventProducer.sendAccountEvent(String.valueOf(account.get().getId()), account);
        return account.get().getBalance();
    }

    public void transfer(long senderId, long receiverId, BigDecimal amount) {
        Optional<Account> sender = _accountRepository.getAccountById(senderId);
        Optional<Account> receiver = _accountRepository.getAccountById(receiverId);
        if (sender.isEmpty()) {
            throw new AccountNotFoundException(senderId);
        }
        if (receiver.isEmpty()) {
            throw new AccountNotFoundException(receiverId);
        }
        if (sender.orElseThrow().getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException();
        }
        if (sender == receiver) {
            throw new SameAccountTransferException();
        }
        BigDecimal newAmount = getNewAmount(amount, sender.get(), receiver.get());
        this.topupWhenTransfering(receiverId, newAmount);
        this.withdraw(senderId, amount);
    }

    private BigDecimal getNewAmount(BigDecimal amount, Account sender, Account receiver) {
        if (sender.getId().equals(receiver.getId())) {
            return amount;
        }

        boolean isFriend = checkIfFriends(sender.getLogin(), receiver.getLogin());

        if (isFriend) {
            return amount.multiply(new BigDecimal("0.97")).setScale(2, RoundingMode.HALF_UP);
        } else {
            return amount.multiply(new BigDecimal("0.9")).setScale(2, RoundingMode.HALF_UP);
        }
    }

    private boolean checkIfFriends(String senderLogin, String receiverLogin) {
        Optional<User> senderUser = _userRepository.findById(senderLogin);
        Optional<User> receiverUser = _userRepository.findById(receiverLogin);
        if (senderUser.isPresent() && receiverUser.isPresent()) {
            return senderUser.get().getFriends().contains(receiverUser.get());
        }
        return false;
    }

    public BigDecimal checkBalance(long accountId) {
        Optional<Account> account = _accountRepository.getAccountById(accountId);
        if (account.isPresent()) {
                return account.get().getBalance();
        }
        throw new AccountNotFoundException(accountId);
    }

    public List<OperationEntity> getOperations(long accountId) {
        Optional<Account> account = _accountRepository.getAccountById(accountId);
        if (account.isEmpty()) {
            throw new AccountNotFoundException(accountId);
        }
        Optional<List<OperationEntity>> operations = _operationRepository.findAllByAccount(account.get());
        return operations.orElse(new ArrayList<>());
    }

    public List<OperationEntity> getOperationsFiltered(String type, Long accountId) {
        List<OperationEntity> operations = _operationRepository.findAll();

        return operations.stream()
                .filter(op -> type == null || op.getType().name().equalsIgnoreCase(type))
                .filter(op -> accountId == null || op.getAccount().getId().equals(accountId))
                .collect(Collectors.toList());
    }

    public List<Account> getAccounts(String login) {
        return _accountRepository.findAllByLogin(login);
    }

    public List<Account> getAllAccounts() {
        return _accountRepository.findAll();
    }

}
