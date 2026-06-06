package com.gympro.model;

/**
 * Một lần hội viên đăng ký / gia hạn một gói tập.
 * Tương ứng 1 dòng trong bảng trung gian memberships.
 */
public class Membership {
    private int id;
    private int memberId;
    private String memberName;
    private int planId;
    private String planName;
    private String startDate;
    private String endDate;
    private long price;
    private String status;   // active | expired | cancelled
    private String note;

    public Membership(int id, int memberId, String memberName, int planId, String planName,
                      String startDate, String endDate, long price, String status, String note) {
        this.id = id;
        this.memberId = memberId;
        this.memberName = memberName;
        this.planId = planId;
        this.planName = planName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.price = price;
        this.status = status;
        this.note = note;
    }

    public int getId() { return id; }
    public int getMemberId() { return memberId; }
    public String getMemberName() { return memberName; }
    public int getPlanId() { return planId; }
    public String getPlanName() { return planName; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    public long getPrice() { return price; }
    public String getStatus() { return status; }
    public String getNote() { return note; }

    public void setStatus(String status) { this.status = status; }
}
