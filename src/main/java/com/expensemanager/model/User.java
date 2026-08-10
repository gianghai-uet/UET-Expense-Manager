package com.expensemanager.model;

public class User {
    // Khởi tạo các tham số username, pass, salt
    private String username;
    private String passwordHash;
    private String salt;

    public User(String username, String passwordHash, String salt) {
        // Constructor có tham số
        this.username  = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
    }

    // getter và setter
    public String getUsername() { return this.username;}
    public void setUsername(String username) {this.username = username;}

    public String getPasswordHash() { return passwordHash;}
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash;}

    public String getSalt() { return salt;}
    public void setSalt(String salt) { this.salt = salt;}




}
