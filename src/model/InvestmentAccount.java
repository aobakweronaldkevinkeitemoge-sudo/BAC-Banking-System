package model;

/**
 * InvestmentAccount
 */
public class InvestmentAccount extends Account
        implements InterestBearing {

    
    public InvestmentAccount(String accountNumber,
            double balance, boolean existingAccount) {

        super(accountNumber, balance);

        if (!existingAccount && balance < 500) {
            throw new IllegalArgumentException(
                "Minimum initial deposit is P500");
        }
    }
    public InvestmentAccount(String accountNumber, double balance) {
    this(accountNumber, balance, false);
}


    @Override
    public boolean withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            return true;
        }

        return false;
    }

    @Override
    public double calculateInterest() {
        return balance * 0.05;
    }

    @Override
    public void applyInterest() {
        balance += calculateInterest();
    }

    @Override
    public String getAccountType() {
        return "Investment Account";
    }
}


   