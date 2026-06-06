package com.gympro.model;

import javafx.beans.property.*;

public class Member {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final StringProperty phone = new SimpleStringProperty();
    private final StringProperty plan = new SimpleStringProperty();
    private final StringProperty status = new SimpleStringProperty();
    private final StringProperty joinDate = new SimpleStringProperty();
    private final StringProperty expiry = new SimpleStringProperty();
    private final StringProperty avatar = new SimpleStringProperty();
    private final StringProperty gender = new SimpleStringProperty();

    public Member(int id, String name, String email, String phone, String plan,
                  String status, String joinDate, String expiry, String avatar) {
        this.id.set(id);
        this.name.set(name);
        this.email.set(email);
        this.phone.set(phone);
        this.plan.set(plan);
        this.status.set(status);
        this.joinDate.set(joinDate);
        this.expiry.set(expiry);
        this.avatar.set(avatar);
        this.gender.set("male");
    }

    // Property accessors
    public IntegerProperty idProperty() { return id; }
    public StringProperty nameProperty() { return name; }
    public StringProperty emailProperty() { return email; }
    public StringProperty phoneProperty() { return phone; }
    public StringProperty planProperty() { return plan; }
    public StringProperty statusProperty() { return status; }
    public StringProperty joinDateProperty() { return joinDate; }
    public StringProperty expiryProperty() { return expiry; }
    public StringProperty avatarProperty() { return avatar; }
    public StringProperty genderProperty() { return gender; }

    // Getters
    public int getId() { return id.get(); }
    public String getName() { return name.get(); }
    public String getEmail() { return email.get(); }
    public String getPhone() { return phone.get(); }
    public String getPlan() { return plan.get(); }
    public String getStatus() { return status.get(); }
    public String getJoinDate() { return joinDate.get(); }
    public String getExpiry() { return expiry.get(); }
    public String getAvatar() { return avatar.get(); }

    // Setters
    public void setName(String v) { name.set(v); }
    public void setEmail(String v) { email.set(v); }
    public void setPhone(String v) { phone.set(v); }
    public void setPlan(String v) { plan.set(v); }
    public void setStatus(String v) { status.set(v); }
    public void setExpiry(String v) { expiry.set(v); }
}
