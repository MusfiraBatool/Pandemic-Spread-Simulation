package com.example;

public class Person {
    private int id;
    private String name;
    private String status;

    public Person(int id, String name) {
        this.id = id;
        this.name = name;
        this.status = "Healthy";
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}