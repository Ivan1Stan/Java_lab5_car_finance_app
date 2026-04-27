package com.client.dto;

public class UserDto {

    private int id;
    private String username;
    private String role;
    private String phone;
    private String email;
    private double balance;
    private String passwordHash;

    public UserDto() {}

    public UserDto(int id, String username, String role, String phone, String email, double balance) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.phone = phone;
        this.email = email;
        this.balance = balance;
    }

    public UserDto(int id, String username, String passwordHash, String role) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    // GETTERS
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public double getBalance() { return balance; }
    public String getPasswordHash() { return passwordHash; }

    // SETTERS
    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setRole(String role) { this.role = role; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setBalance(double balance) { this.balance = balance; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
}
