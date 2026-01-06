package com.example.gestionstock.model;

public class Category {
    private int id;
    private String name;
    private String parent;

    public Category() {}
    public Category(int id, String name, String parent) {
        this.id = id;
        this.name = name;
        this.parent = parent;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getParent() { return parent; }
    public void setParent(String parent) { this.parent = parent; }

    // This ensures that the ComboBox and Debugging logs show the actual name
    @Override
    public String toString() {
        return name != null ? name : "Unnamed Category";
    }
}