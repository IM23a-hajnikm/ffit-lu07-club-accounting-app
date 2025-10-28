package ch.bzz.model;

public class Account {
    private String number;          // e.g., 1000
    private String name;            // e.g., Kasse
    private AccountType type;       // asset/liability/revenue/expense

    public Account() {}

    public Account(String number, String name, AccountType type) {
        this.number = number;
        this.name = name;
        this.type = type;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType type) {
        this.type = type;
    }
}


