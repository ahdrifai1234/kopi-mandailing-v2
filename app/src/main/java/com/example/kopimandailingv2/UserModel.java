package com.example.kopimandailingv2;

/**
 * File: app/src/main/java/com/example/kopimandailingv2/UserModel.java
 * Tujuan: Model data pengguna dengan getter dan setter.
 */
public class UserModel {
    private String fullname;
    private String username;
    private String password;
    private String role;

    public UserModel() {
    }

    public UserModel(String fullname, String username, String password, String role) {
        this.fullname = fullname;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}