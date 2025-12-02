package jm.task.core.jdbc.service;

import jm.task.core.jdbc.dao.UserDao;
import jm.task.core.jdbc.model.User;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserDao userDao;

    @Override
    public void createUsersTable() {
        log.info("Service: createUsersTable called");
        userDao.createUsersTable();
    }

    @Override
    public void dropUsersTable() {
        log.info("Service: dropUsersTable called");
        userDao.dropUsersTable();
    }

    @Override
    public void saveUser(String name, String lastName, byte age) {
        log.info("Service: saveUser called for user {} {}, age {}", name, lastName, age);
        userDao.saveUser(name, lastName, age);
        log.info("User с именем - Marya добавлен в базу данных");
    }

    @Override
    public void removeUserById(long id) {
        log.info("Service: removeUserById called for user with id {}", id);
        userDao.removeUserById(id);
    }

    @Override
    public List<User> getAllUsers(int page, int size) {
        log.info("Service: getAllUsers called");
        return userDao.getAllUsers(page, size);
    }

    @Override
    public void cleanUsersTable() {
        log.info("Service: cleanUsersTable called");
        userDao.cleanUsersTable();
    }
}
