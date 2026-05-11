package com.health.service;

import com.health.dao.PatientDAO;
import com.health.model.Patient;
import java.util.List;

public class PatientService {

    private final PatientDAO patientDAO = new PatientDAO();

    public void registerPatient(Patient patient) throws Exception {
        if (patient.getFullName() == null || patient.getFullName().trim().isEmpty())
            throw new Exception("Full name is required.");
        if (patient.getDateOfBirth() == null)
            throw new Exception("Date of birth is required.");
        if (patient.getPhone() == null || patient.getPhone().trim().isEmpty())
            throw new Exception("Phone number is required.");

        if (!patientDAO.save(patient))
            throw new Exception("Failed to save patient details.");
    }

    public Patient getPatientByUserId(int userId) throws Exception {
        Patient p = patientDAO.findByUserId(userId);
        if (p == null) throw new Exception("Patient profile not found.");
        return p;
    }

    public List<Patient> getAllPatients() throws Exception {
        return patientDAO.findAll();
    }

    public void updatePatient(Patient patient) throws Exception {
        if (patient.getFullName() == null || patient.getFullName().trim().isEmpty())
            throw new Exception("Full name is required.");
        if (!patientDAO.update(patient))
            throw new Exception("Failed to update patient details.");
    }
}