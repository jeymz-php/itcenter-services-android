package com.example.uccitcenterservices.models;

public class User {
    private int id;
    private String id_number;
    private String first_name;
    private String last_name;
    private String full_name;
    private String email;
    private String campus;
    private String campus_label;
    private String user_type;
    private String status;
    private boolean research_restricted;
    private String profile_picture_url;

    public int getId() { return id; }
    public String getIdNumber() { return id_number; }
    public String getFirstName() { return first_name; }
    public String getLastName() { return last_name; }
    public String getFullName() { return full_name; }
    public String getEmail() { return email; }
    public String getCampus() { return campus; }
    public String getCampusLabel() { return campus_label; }
    public String getUserType() { return user_type; }
    public String getStatus() { return status; }
    public boolean isResearchRestricted() { return research_restricted; }
    public String getProfilePictureUrl() { return profile_picture_url; }
}