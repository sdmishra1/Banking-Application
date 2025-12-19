package com.bank.controller;

import com.bank.dto.DepositRequest;
import com.bank.dto.TransferRequest;
import com.bank.dto.WithdrawRequest;
import com.bank.entity.BankAccount;
import com.bank.entity.Transaction;
import com.bank.repository.TransactionRepository;
import com.bank.service.BankAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
public class BankAccountController {
    private final BankAccountService bankAccountService;
    private final TransactionRepository transactionRepository;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create")
    public BankAccount createAccount(@RequestParam String email){
        return bankAccountService.createAccount(email);

    }


    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/{accNo}")
    public BankAccount getAccount(@PathVariable String accNo){
        return bankAccountService.getAccount(accNo);
    }


    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @PostMapping("/deposit")
    public BankAccount deposit(@RequestBody DepositRequest request){
        return bankAccountService.deposit(request.getAccountNumber(), request.getAmount());
    }


    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @PostMapping("/withdraw")
    public BankAccount withdraw(@RequestBody WithdrawRequest request){
        return bankAccountService.withdraw(request.getAccountNumber(), request.getAmount());
    }


    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferRequest request){
        bankAccountService.transfer(
                request.getFromAccount(),
                request.getToAccount(),
                request.getAmount()
        );
        return "Transfer Successful";

    }

    @GetMapping("/{accNo}/transactions")
    public ResponseEntity<List<Transaction>> getTransactionHistory(@PathVariable String accNo) {
        List<Transaction> transactions = transactionRepository.findByAccount_AccountNumber(accNo);
        return ResponseEntity.ok(transactions);
    }


}
