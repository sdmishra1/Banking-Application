package com.bank.service.Impl;

import com.bank.entity.BankAccount;
import com.bank.entity.Transaction;
import com.bank.entity.User;
import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.UserNotFoundException;
import com.bank.repository.BankAccountRepository;
import com.bank.repository.TransactionRepository;
import com.bank.repository.UserRepository;
import com.bank.service.BankAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.bank.exception.AccountNotFoundException;

import java.time.LocalDateTime;
import java.util.UUID;
@Service
@RequiredArgsConstructor
public class BankAccountServiceImpl implements BankAccountService {

    private final BankAccountRepository bankAccountRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    @Override
    public BankAccount createAccount(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() ->new UserNotFoundException("User","email",email));
        BankAccount account = BankAccount.builder().accountNumber(UUID.randomUUID().toString().substring(0,10)).balance(0.0)
                .user(user).build();
        return bankAccountRepository.save(account);
    }

    @Override
    public BankAccount getAccount(String accountNumber) {
        return  bankAccountRepository.findByAccountNumber(accountNumber).orElseThrow(
                ()->new UserNotFoundException("BankAccount","accountNumber",accountNumber));

    }

    @Override
    public BankAccount deposit(String accountNumber, Double amount) {
        BankAccount account = bankAccountRepository.findByAccountNumber(accountNumber).orElseThrow(()
                -> new AccountNotFoundException("BankAccount", "accountNumber", accountNumber));
        account.setBalance(account.getBalance() + amount);
         bankAccountRepository.save(account);
        Transaction tx = Transaction.builder()
                .type("DEPOSIT")
                .amount(amount)
                .timestamp(LocalDateTime.now())
                .account(account)
                .toAccount(accountNumber)
                .build();
        transactionRepository.save(tx);
        return account;

    }

    @Override
    public BankAccount withdraw(String accountNumber, Double amount) {
        BankAccount account = bankAccountRepository.findByAccountNumber(accountNumber).orElseThrow(()->new AccountNotFoundException("BankAccount","accountNumber",accountNumber));
//        if(account ==null) throw new  ResponseStatusException(HttpStatus.BAD_REQUEST,"account not found");
       if(account.getBalance()<amount) throw new InsufficientBalanceException("Insufficient balance!");
       account.setBalance(account.getBalance()-amount);
         bankAccountRepository.save(account);
        Transaction tx = Transaction.builder()
                .type("WITHDRAW")
                .amount(amount)
                .timestamp(LocalDateTime.now())
                .account(account)
                .fromAccount(accountNumber)
                .build();
        transactionRepository.save(tx);
        return account;


    }

    @Override
    @Transactional
    public void transfer(String fromAccount, String toAccount, Double amount) {
        BankAccount source = bankAccountRepository.findByAccountNumber(fromAccount)
                .orElseThrow(() -> new AccountNotFoundException("BankAccount", "accountNumber", fromAccount));

        BankAccount destination = bankAccountRepository.findByAccountNumber(toAccount)
                .orElseThrow(() -> new AccountNotFoundException("BankAccount", "accountNumber", toAccount));

        if (source.getBalance() < amount) {
            throw new InsufficientBalanceException("Insufficient balance in account: " + fromAccount);
        }

        source.setBalance(source.getBalance() - amount);
        destination.setBalance(destination.getBalance() + amount);

        bankAccountRepository.save(source);
        bankAccountRepository.save(destination);

        Transaction tx = Transaction.builder()
                .type("TRANSFER")
                .amount(amount)
                .timestamp(LocalDateTime.now())
                .account(source)
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .build();
        transactionRepository.save(tx);



    }
}
