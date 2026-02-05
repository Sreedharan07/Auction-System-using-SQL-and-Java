package com.example;

public class User {
    public int id;
    public String username;
    public String role;

    public User(int id, String username, String role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    @Override
    public String toString() {
        return username + " (" + role + ")";
    }
}
