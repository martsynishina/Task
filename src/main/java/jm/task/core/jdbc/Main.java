package jm.task.core.jdbc;

import jm.task.core.jdbc.dao.UserDaoHibernateImpl;
import jm.task.core.jdbc.dao.UserDaoJDBCImpl;
import jm.task.core.jdbc.service.UserService;
import jm.task.core.jdbc.service.UserServiceImpl;

public class Main {
    public static void main(String[] args) {

        UserService userService = new UserServiceImpl(new UserDaoHibernateImpl());

        userService.createUsersTable();

        userService.saveUser("Ekaterina", "Ivanova", (byte) 23);
        System.out.println("User c именем - Ekaterina добавлен в базу данных");

        userService.saveUser("Ivan", "Vasilyev", (byte) 45);
        System.out.println("User с именем - Ivan добавлен в базу данных");

        userService.saveUser("Marya", "Petrova", (byte) 56);
        System.out.println("User с именем - Marya добавлен в базу данных");

        userService.saveUser("Ruslan", "Popov", (byte) 34);
        System.out.println("User с именем - Ruslan добавлен в базу данных");

        System.out.println(userService.getAllUsers());

        userService.cleanUsersTable();
        userService.dropUsersTable();
    }
}