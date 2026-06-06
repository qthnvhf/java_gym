package com.gympro.model;

/**
 * Phân công một HLV phụ trách một hội viên, kèm lịch tập.
 * Tương ứng 1 dòng trong bảng trung gian coach_assignments.
 */
public class CoachAssignment {
    private int id;
    private int coachId;
    private String coachName;
    private int memberId;
    private String memberName;
    private String schedule;
    private String startDate;
    private String endDate;
    private String status;   // active | paused | ended
    private String note;

    public CoachAssignment(int id, int coachId, String coachName, int memberId, String memberName,
                           String schedule, String startDate, String endDate, String status, String note) {
        this.id = id;
        this.coachId = coachId;
        this.coachName = coachName;
        this.memberId = memberId;
        this.memberName = memberName;
        this.schedule = schedule;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.note = note;
    }

    public int getId() { return id; }
    public int getCoachId() { return coachId; }
    public String getCoachName() { return coachName; }
    public int getMemberId() { return memberId; }
    public String getMemberName() { return memberName; }
    public String getSchedule() { return schedule; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    public String getStatus() { return status; }
    public String getNote() { return note; }

    public void setStatus(String status) { this.status = status; }
    public void setSchedule(String schedule) { this.schedule = schedule; }
}
