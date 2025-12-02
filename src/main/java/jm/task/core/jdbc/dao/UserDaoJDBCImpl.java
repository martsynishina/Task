package jm.task.core.jdbc.dao;

import jm.task.core.jdbc.exception.DataBaseException;
import jm.task.core.jdbc.exception.ErrorTypes;
import jm.task.core.jdbc.model.User;
import jm.task.core.jdbc.util.Util;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@NoArgsConstructor
public class UserDaoJDBCImpl implements UserDao {

    private static final String SQL_INSERT_USER = "INSERT INTO users (name, lastName, age) VALUES (?, ?, ?)";
    private static final String SQL_CREATE_TABLE = "CREATE TABLE IF NOT EXISTS users ("
            + "id SERIAL PRIMARY KEY, "
            + "name VARCHAR(40) NOT NULL, "
            + "lastName VARCHAR(50) NOT NULL, "
            + "age SMALLINT)";
    private static final String SQL_DROP_TABLE = "DROP TABLE IF EXISTS users";
    private static final String SQL_TRUNCATE_TABLE = "TRUNCATE TABLE users RESTART IDENTITY";
    private static final String SQL_DELETE_USER = "DELETE FROM users WHERE id = ?";
    private static final String SQL_SELECT_ALL_USERS = "SELECT id, name, lastName, age FROM users ORDER BY id LIMIT ? OFFSET ?";


    public void createUsersTable() {

        log.debug("Creating new users table");

        try (Connection connection = Util.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(SQL_CREATE_TABLE);

            log.info("New users table created or already exists");

        } catch (SQLException e) {
            log.error("Error while creating users table", e);
            throw new DataBaseException(ErrorTypes.CREATE_TABLE_ERROR, "Error while creating users table", e);
        }
    }

    public void dropUsersTable() {

        log.debug("Dropping users table");

        try (Connection connection = Util.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(SQL_DROP_TABLE);

            log.info("Users table dropped or didn't exist");

        } catch (SQLException e) {
            log.error("Error while dropping users table", e);
            throw new DataBaseException(ErrorTypes.DROP_TABLE_ERROR, "Error while dropping users table", e);
        }
    }

    public void saveUser(String name, String lastName, byte age) {

        log.debug("Saving user {} {} (age {})", name, lastName, age);

        try (Connection connection = Util.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_INSERT_USER)) {

            preparedStatement.setString(1, name);
            preparedStatement.setString(2, lastName);
            preparedStatement.setByte(3, age);

            preparedStatement.executeUpdate();

            log.info("User {} {} (age {}) saved", name, lastName, age);

        } catch (SQLException e) {
            log.error("Error while saving user {} {} (age {})", name, lastName, age, e);
            throw new DataBaseException(ErrorTypes.SAVE_USER_ERROR, "Error while saving user", e);
        }
    }

    public void removeUserById(long id) {

        log.debug("Removing user with id {}", id);

        try (Connection connection = Util.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_DELETE_USER)) {

            preparedStatement.setLong(1, id);

            int rows = preparedStatement.executeUpdate();
            if (rows == 1) {
                log.info("User with id {} was deleted", id);
            } else {
                log.info("User with id {} not found", id);
            }
        } catch (SQLException e) {
            log.error("Error while removing user with id {}", id, e);
            throw new DataBaseException(ErrorTypes.REMOVE_USER_ERROR, "Error while removing user with id " + id , e);
        }
    }

    public List<User> getAllUsers(int page, int size) {

        if (page < 1 || size <1) {
            throw new IllegalArgumentException("Page and size must be >= 1");
        }

        int offset = (page - 1) * size;
        List<User> users = new ArrayList<>();
        log.debug("Getting all users");

        try (Connection connection = Util.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_ALL_USERS);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            preparedStatement.setInt(1, size);
            preparedStatement.setInt(2, offset);

            while (resultSet.next()) {
                long id = resultSet.getLong("id");
                String name = resultSet.getString("name");
                String lastName = resultSet.getString("lastName");
                byte age = resultSet.getByte("age");

                User user = new User(id, name, lastName, age);
                users.add(user);
            }
            log.info("Selected {} users, {} page", users.size(), page);
            return users;
        } catch (SQLException e) {
            log.error("Error while selecting all users", e);
            throw new DataBaseException(ErrorTypes.GET_USERS_ERROR, "Error while selecting all users", e);
        }
    }

    public void cleanUsersTable() {

        log.debug("Cleaning users table");

        try (Connection connection = Util.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(SQL_TRUNCATE_TABLE);

            log.info("Users table truncated");

        } catch (SQLException e) {
            log.error("Error while cleaning users table", e);
            throw new DataBaseException(ErrorTypes.CLEAN_TABLE_ERROR, "Error while cleaning users table", e);
        }
    }
}
