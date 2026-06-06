package com.gympro.model;

public class Coach {
    private int id;
    private String name;
    private String phone;
    private String email;
    private String specialty;
    private String experience;
    private String certifications;
    private String bio;
    private String status;
    private String avatar;

    public Coach(int id, String name, String phone, String email, String specialty,
                 String experience, String certifications, String bio, String status, String avatar) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.specialty = specialty;
        this.experience = experience;
        this.certifications = certifications;
        this.bio = bio;
        this.status = status;
        this.avatar = avatar;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getSpecialty() { return specialty; }
    public String getExperience() { return experience; }
    public String getCertifications() { return certifications; }
    public String getBio() { return bio; }
    public String getStatus() { return status; }
    public String getAvatar() { return avatar; }
    public void setStatus(String s) { this.status = s; }
    public void setName(String n) { this.name = n; }
    public void setPhone(String p) { this.phone = p; }
    public void setEmail(String e) { this.email = e; }
    public void setSpecialty(String s) { this.specialty = s; }
    public void setExperience(String e) { this.experience = e; }
    public void setCertifications(String c) { this.certifications = c; }
    public void setBio(String b) { this.bio = b; }
}
