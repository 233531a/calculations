package com.example.calculations.models;

public class HistoryRecord {
    private final int id;
    private final String username;
    private final String calculator;
    private final String inputData;
    private final String result;
    private final String createdAt;

    public HistoryRecord(int id, String username, String calculator, String inputData, String result, String createdAt) {
        this.id = id;
        this.username = username;
        this.calculator = calculator;
        this.inputData = inputData;
        this.result = result;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getCalculator() { return calculator; }
    public String getInputData() { return inputData; }
    public String getResult() { return result; }
    public String getCreatedAt() { return createdAt; }
}
