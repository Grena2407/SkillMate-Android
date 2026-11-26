package com.example.log_reg;

public class User {
    // These variable names MUST match your Firestore fields exactly
    private String fullName;
    private String email;
    private Boolean verified;

    // A public no-argument constructor is REQUIRED for Firestore
    public User() {}

    // Getters are also REQUIRED for Firestore to work
    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }
    public Boolean getVerified() {
        return verified;
    }
}
