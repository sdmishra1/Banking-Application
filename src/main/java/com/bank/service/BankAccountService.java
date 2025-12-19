package com.bank.service;

import com.bank.entity.BankAccount;

public interface BankAccountService {
    BankAccount createAccount(String email);
    BankAccount getAccount(String accountNumber);
    BankAccount deposit(String accountNumber , Double amount);
    BankAccount withdraw(String accountNumber,  Double amount);
    void transfer(String fromAccount,String toAccount,Double amount);
}
