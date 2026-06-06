package com.gympro.model;

public class Payment {
    private int id;
    private String memberName;
    private String plan;
    private long amount;
    private String method;
    private String date;

    public Payment(int id, String memberName, String plan, long amount, String method, String date) {
        this.id = id;
        this.memberName = memberName;
        this.plan = plan;
        this.amount = amount;
        this.method = method;
        this.date = date;
    }

    public int getId() { return id; }
    public String getMemberName() { return memberName; }
    public String getPlan() { return plan; }
    public long getAmount() { return amount; }
    public String getMethod() { return method; }
    public String getDate() { return date; }
}
