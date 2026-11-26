package model;

import java.util.ArrayList;

public class Customer {

    private String customerId;
    private String firstName;
    private String surname;
    private String address;
    private String contactDetails;
    private boolean employed;

    private ArrayList<Account> accounts;

    public Customer(String customerId, String firstName,
            String surname, String address,
            String contactDetails, boolean employed) {

        this.customerId = customerId;
        this.firstName = firstName;
        this.surname = surname;
        this.address = address;
        this.contactDetails = contactDetails;
        this.employed = employed;

        accounts = new ArrayList<>();
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getSurname() {
        return surname;
    }

    public String getAddress() {
        return address;
    }

    public String getContactDetails() {
        return contactDetails;
    }

    public boolean isEmployed() {
        return employed;
    }

    public String getFullName() {
        return firstName + " " + surname;
    }

    public void addAccount(Account account) {
        accounts.add(account);
    }

    public ArrayList<Account> getAccounts() {
        return new ArrayList<>(accounts);
    }
}