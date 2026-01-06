package com.example.gestionstock.model;

public class Employee {
    private int id;
    private String name;
    private String email;
    private String position;
    private int userId;

    public Employee() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
}