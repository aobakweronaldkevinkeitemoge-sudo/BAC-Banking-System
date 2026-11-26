package model;

public class SavingsAccount extends Account
        implements InterestBearing {

    public SavingsAccount(String accountNumber, double balance) {
        super(accountNumber, balance);
    }

    @Override
    public boolean withdraw(double amount) {
        return false;
    }

    @Override
    public double calculateInterest() {
        return balance * 0.0005;
    }

    @Override
    public void applyInterest() {
        balance += calculateInterest();
    }

    @Override
    public String getAccountType() {
        return "Savings Account";
    }
}