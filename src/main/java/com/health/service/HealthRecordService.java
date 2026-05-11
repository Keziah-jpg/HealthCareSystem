package com.health.service;

import com.health.dao.HealthRecordDAO;
import com.health.model.HealthRecord;
import java.time.LocalDate;
import java.util.List;

public class HealthRecordService {

    private final HealthRecordDAO healthRecordDAO = new HealthRecordDAO();

    public void addRecord(HealthRecord record) throws Exception {
        if (record.getDiagnosis() == null || record.getDiagnosis().trim().isEmpty())
            throw new Exception("Diagnosis is required.");
        record.setRecordDate(LocalDate.now());
        if (!healthRecordDAO.save(record))
            throw new Exception("Failed to save health record.");
    }

    public List<HealthRecord> getRecordsByPatient(int patientId) throws Exception {
        return healthRecordDAO.findByPatientId(patientId);
    }

    public List<HealthRecord> getAllRecords() throws Exception {
        return healthRecordDAO.findAll();
    }
}
