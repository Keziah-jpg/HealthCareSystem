package com.health.service;

import com.health.dao.DoctorDAO;
import com.health.model.Doctor;
import java.util.List;

public class DoctorService {

    private final DoctorDAO doctorDAO = new DoctorDAO();

    public void registerDoctor(Doctor doctor) throws Exception {
        if (doctor.getFullName() == null || doctor.getFullName().trim().isEmpty())
            throw new Exception("Full name is required.");
        if (doctor.getSpecialization() == null || doctor.getSpecialization().trim().isEmpty())
            throw new Exception("Specialization is required.");
        if (doctor.getAvailableTimeStart() == null || doctor.getAvailableTimeEnd() == null)
            throw new Exception("Available hours are required.");
        if (!doctor.getAvailableTimeEnd().isAfter(doctor.getAvailableTimeStart()))
            throw new Exception("End time must be after start time.");

        if (!doctorDAO.save(doctor))
            throw new Exception("Failed to save doctor details.");
    }

    public Doctor getDoctorByUserId(int userId) throws Exception {
        Doctor d = doctorDAO.findByUserId(userId);
        if (d == null) throw new Exception("Doctor profile not found.");
        return d;
    }

    public List<Doctor> getAllDoctors() throws Exception {
        return doctorDAO.findAll();
    }

    public void updateDoctor(Doctor doctor) throws Exception {
        if (doctor.getFullName() == null || doctor.getFullName().trim().isEmpty())
            throw new Exception("Full name is required.");
        if (!doctorDAO.update(doctor))
            throw new Exception("Failed to update doctor details.");
    }
}
