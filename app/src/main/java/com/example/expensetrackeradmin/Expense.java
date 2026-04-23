package com.example.expensetrackeradmin;

public class Expense {
    private int id;
    private String type, date, method, claimant, status;
    private double amount;

    public Expense(int id, String type, double amount, String date, String method, String claimant, String status) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.date = date;
        this.method = method;
        this.claimant = claimant;
        this.status = status;
    }

    // Các hàm Getter để lấy dữ liệu
    public int getId() { return id; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }
    public String getMethod() { return method; }
    public String getClaimant() { return claimant; }
    public String getStatus() { return status; }
}