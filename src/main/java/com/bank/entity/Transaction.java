package com.bank.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;
    private Double amount;
    private LocalDateTime timestamp;

    private String fromAccount;
    private String toAccount;

    @ManyToOne
    @JoinColumn(name = "account_id")
    private BankAccount account;
}