package com.urldownloader.model.bo;

import com.urldownloader.model.bean.User;
import com.urldownloader.model.dao.UserDAO;
import java.sql.Timestamp;

public class UserBO {

    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) {
        return userDAO.findByUsernameAndPassword(username, password);
    }

    public boolean register(User user) {
        user.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        return userDAO.create(user);
    }
}
