package jm.task.core.jdbc;

import jm.task.core.jdbc.dao.UserDaoHibernateImpl;
import jm.task.core.jdbc.dao.UserDaoJDBCImpl;
import jm.task.core.jdbc.service.UserService;
import jm.task.core.jdbc.service.UserServiceImpl;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Main {
    public static void main(String[] args) {

        UserService userService = new UserServiceImpl(new UserDaoHibernateImpl());

        userService.createUsersTable();

        userService.saveUser("Ekaterina", "Ivanova", (byte) 23);

        userService.saveUser("Ivan", "Vasilyev", (byte) 45);

        userService.saveUser("Marya", "Petrova", (byte) 56);

        userService.saveUser("Ruslan", "Popov", (byte) 34);

        log.info(userService.getAllUsers(1, 20).toString());

        userService.cleanUsersTable();
        userService.dropUsersTable();
    }
}