package jm.task.core.jdbc.service;

import jm.task.core.jdbc.dao.UserDao;
import jm.task.core.jdbc.model.User;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class UserServiceImpl implements UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserDao userDao;

    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public void createUsersTable() {
        logger.info("Service: createUsersTable called");
        userDao.createUsersTable();
    }

    @Override
    public void dropUsersTable() {
        logger.info("Service: dropUsersTable called");
        userDao.dropUsersTable();
    }

    @Override
    public void saveUser(String name, String lastName, byte age) {
        logger.info("Service: saveUser called for user {} {}, age {}", name, lastName, age);
        userDao.saveUser(name, lastName, age);
    }

    @Override
    public void removeUserById(long id) {
        logger.info("Service: removeUserById called for user with id {}", id);
        userDao.removeUserById(id);
    }

    @Override
    public List<User> getAllUsers() {
        logger.info("Service: getAllUsers called");
        return userDao.getAllUsers();
    }

    @Override
    public void cleanUsersTable() {
        logger.info("Service: cleanUsersTable called");
        userDao.cleanUsersTable();
    }
}
