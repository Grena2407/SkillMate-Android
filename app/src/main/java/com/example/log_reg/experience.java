package com.example.log_reg;

import com.google.firebase.Timestamp;

public class experience {
    private String experienceId;
    private String userId;
    private String userName;
    private String companyName;
    private String jobRole;
    private String summary;
    private Timestamp timestamp;

    public experience() {} // Required for Firestore

    public experience(String experienceId, String userId, String userName, String companyName, String jobRole, String summary, Timestamp timestamp) {
        this.experienceId = experienceId;
        this.userId = userId;
        this.userName = userName;
        this.companyName = companyName;
        this.jobRole = jobRole;
        this.summary = summary;
        this.timestamp = timestamp;
    }

    // Getters
    public String getExperienceId() { return experienceId; }
    public String getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getCompanyName() { return companyName; }
    public String getJobRole() { return jobRole; }
    public String getSummary() { return summary; }
    public Timestamp getTimestamp() { return timestamp; }
}
