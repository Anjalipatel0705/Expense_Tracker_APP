package com.example.expensetracker;

public class Transaction {
    private long id;
    private String type;
    private double amount;
    private String category;
    private String note;
    private String dateTime;

    public Transaction(long id, String type, double amount, String category, String note, String dateTime) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.dateTime = dateTime;
    }

    // Getters
    public long getId() { return id; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getNote() { return note; }
    public String getDateTime() { return dateTime; }

    // Setters (if required)
    public void setType(String type) { this.type = type; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setCategory(String category) { this.category = category; }
    public void setNote(String note) { this.note = note; }
    public void setDateTime(String dateTime) { this.dateTime = dateTime; }
}
