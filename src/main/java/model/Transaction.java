package model;

import java.time.LocalDate;
import java.math.BigDecimal;

public class Transaction {

    // ATTRIBUTES: name, amount, date, category
    private int id;
    private String name;
    private double amount;
    private String type;
    private String category;  // extra class with categories?
    private LocalDate date;

    public Transaction(String name, double amount, String type, String category, LocalDate date) {
        this.name = name;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.date = date;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public double getAmount() { return amount; }
    public String getType() { return type; }
    public String getCategory() { return category; }
    public LocalDate getDate() { return date; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setType(String type) { this.type = type; }
    public void setCategory(String category) { this.category = category; }
    public void setDate(LocalDate date) { this.date = date; }


}
