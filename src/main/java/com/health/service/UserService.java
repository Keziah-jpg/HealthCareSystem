package com.health.service;

import com.health.dao.UserDAO;
import com.health.model.User;
import org.mindrot.jbcrypt.BCrypt;

public class UserService {

    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) throws Exception {
        if (username == null || username.trim().isEmpty())
            throw new Exception("Username cannot be empty.");
        if (password == null || password.trim().isEmpty())
            throw new Exception("Password cannot be empty.");

        User user = userDAO.findByUsername(username.trim());
        if (user == null)
            throw new Exception("No account found with that username.");
        if (!BCrypt.checkpw(password, user.getPassword()))
            throw new Exception("Incorrect password.");

        return user;
    }

    public void registerPatient(String username, String password) throws Exception {
        validateCredentials(username, password);
        if (userDAO.findByUsername(username.trim()) != null)
            throw new Exception("Username already taken. Choose another.");

        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(BCrypt.hashpw(password, BCrypt.gensalt(12)));
        user.setRole("PATIENT");

        if (!userDAO.save(user))
            throw new Exception("Registration failed. Please try again.");
    }

    public void registerDoctor(String username, String password) throws Exception {
        validateCredentials(username, password);
        if (userDAO.findByUsername(username.trim()) != null)
            throw new Exception("Username already taken. Choose another.");

        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(BCrypt.hashpw(password, BCrypt.gensalt(12)));
        user.setRole("DOCTOR");

        if (!userDAO.save(user))
            throw new Exception("Failed to register doctor.");
    }

    public int getUserIdByUsername(String username) throws Exception {
        int id = userDAO.getGeneratedId(username.trim());
        if (id == -1) throw new Exception("User not found after registration.");
        return id;
    }

    public boolean deleteUser(int userId) throws Exception {
        return userDAO.deleteById(userId);
    }

    private void validateCredentials(String username, String password) throws Exception {
        if (username == null || username.trim().isEmpty())
            throw new Exception("Username cannot be empty.");
        if (password == null || password.length() < 6)
            throw new Exception("Password must be at least 6 characters.");
    }
}