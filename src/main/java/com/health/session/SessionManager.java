package com.health.session;

import com.health.model.Doctor;
import com.health.model.Patient;
import com.health.model.User;

public class SessionManager {

    private static SessionManager instance;
    private User currentUser;
    private Patient currentPatient;
    private Doctor currentDoctor;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    public void setCurrentUser(User user) { this.currentUser = user; }
    public User getCurrentUser() { return currentUser; }

    public void setCurrentPatient(Patient patient) { this.currentPatient = patient; }
    public Patient getCurrentPatient() { return currentPatient; }

    public void setCurrentDoctor(Doctor doctor) { this.currentDoctor = doctor; }
    public Doctor getCurrentDoctor() { return currentDoctor; }

    public void logout() {
        this.currentUser = null;
        this.currentPatient = null;
        this.currentDoctor = null;
    }

    public boolean isAdmin()   { return currentUser != null && "ADMIN".equals(currentUser.getRole()); }
    public boolean isDoctor()  { return currentUser != null && "DOCTOR".equals(currentUser.getRole()); }
    public boolean isPatient() { return currentUser != null && "PATIENT".equals(currentUser.getRole()); }
}
