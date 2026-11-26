package model;

public class ChequeAccount extends Account {

    private String employerName;
    private String employerAddress;

    public ChequeAccount(String accountNumber, double balance,
            boolean employed, String employerName,
            String employerAddress) {

        super(accountNumber, balance);

        if (!employed) {
            throw new IllegalArgumentException(
                "Customer must be employed");
        }

        if (employerName == null || employerName.isBlank()
                || employerAddress == null
                || employerAddress.isBlank()) {
            throw new IllegalArgumentException(
                "Employer details are required");
        }

        this.employerName = employerName;
        this.employerAddress = employerAddress;
    }

    public String getEmployerName() {
        return employerName;
    }

    public String getEmployerAddress() {
        return employerAddress;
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
    public String getAccountType() {
        return "Cheque Account";
    }
}