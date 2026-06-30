package com.daniel.asystent_finansowy.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.List; // DODANY IMPORT

@Entity
@Table(name="budgets")
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal balance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Transaction> transactions;

    public Budget() {}

    public Budget(String name, BigDecimal balance, User user) {
        this.name = name;
        this.balance = balance;
        this.user = user;
    }


    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}

    public String getName() {return name;}
    public void setName(String name) {this.name = name;}

    public BigDecimal getBalance() {return balance;}
    public void setBalance(BigDecimal balance) {this.balance = balance;}

    public User getUser() {return user;}
    public void setUser(User user) {this.user = user;}

    public List<Transaction> getTransactions() {return transactions;}

    public void setTransactions(List<Transaction> transactions) {this.transactions = transactions;}
}