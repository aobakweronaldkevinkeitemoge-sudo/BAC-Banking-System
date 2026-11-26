
package model;

import java.time.LocalDateTime;

public class Transaction {

    private String accountNumber;
    private String transactionType;
    private double amount;
    private LocalDateTime date;

    // Constructor for new transactions
    public Transaction(String accountNumber,
            String transactionType, double amount) {

        this(accountNumber, transactionType,
            amount, LocalDateTime.now());
    }

    // Constructor for saved transactions
    public Transaction(String accountNumber,
            String transactionType, double amount,
            LocalDateTime date) {

        this.accountNumber = accountNumber;
        this.transactionType = transactionType;
        this.amount = amount;
        this.date = date;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getDate() {
        return date;
    }
}
