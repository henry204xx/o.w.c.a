package com.labpro.controller;

import com.labpro.enumeration.*;
import com.labpro.interfaces.*;

public class Account implements Identifiable<String> {
    private String username;
    private String password;
    private String profilePicture;
    private AccountType accountType;

    // Default Constructor
    public Account() {
        this.username = "No Username";
        this.password = "No Password";
        this.profilePicture = "default.png";
        this.accountType = AccountType.Courier;
    }

    // Parameterized constructor
    public Account(String username, String password, String profilePicture, AccountType accountType) {
        this.username = username;
        this.password = password;
        this.profilePicture = profilePicture;
        this.accountType = accountType;
    }

    // Getter
    public String getUsername() { return username; }
    public String getPrimaryKey(){ return getUsername(); }
    public String getPassword() { return password; }
    public String getProfilePicture() { return profilePicture; }
    public AccountType getAccountType() { return accountType; }

    // Setter
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }
    public void setAccountType(AccountType accountType) { this.accountType = accountType; }

    // Print
    public void print(){
        System.out.println("=== Account ===");
        System.out.println("Username: " + username);
        System.out.println("Password: " + password);
        System.out.println("Profile Picture: " + profilePicture);
        System.out.println("Account Type: " + accountType);
    }

    public boolean isDefault() {
        return "No Username".equals(username) &&
                "No Password".equals(password) &&
                "default.png".equals(profilePicture) &&
                accountType == AccountType.Courier;
    }
}
