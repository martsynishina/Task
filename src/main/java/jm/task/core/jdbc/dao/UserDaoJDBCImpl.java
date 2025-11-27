package jm.task.core.jdbc.dao;

import jm.task.core.jdbc.exception.DaoException;
import jm.task.core.jdbc.model.User;
import jm.task.core.jdbc.util.Util;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserDaoJDBCImpl implements UserDao {
    private static final Logger logger = LoggerFactory.getLogger(UserDaoJDBCImpl.class);

    private static final String SQL_INSERT_USER = "INSERT INTO users (name, lastName, age) VALUES (?, ?, ?)";
    private static final String SQL_CREATE_TABLE = "CREATE TABLE IF NOT EXISTS users ("
            + "id SERIAL PRIMARY KEY, "
            + "name VARCHAR(40) NOT NULL, "
            + "lastName VARCHAR(50) NOT NULL, "
            + "age SMALLINT)";
    private static final String SQL_DROP_TABLE = "DROP TABLE IF EXISTS users";
    private static final String SQL_TRUNCATE_TABLE = "TRUNCATE TABLE users RESTART IDENTITY";
    private static final String SQL_DELETE_USER = "DELETE FROM users WHERE id = ?";
    private static final String SQL_SELECT_ALL_USERS = "SELECT id, name, lastName, age FROM users";

    public UserDaoJDBCImpl() {

    }

    public void createUsersTable() {

        logger.debug("Creating new users table");
        logger.debug("SQL: {}", SQL_CREATE_TABLE);

        try (Connection connection = Util.getConnection();
             Statement statement = connection.createStatement()) {

            logger.debug("Connection established");

            statement.executeUpdate(SQL_CREATE_TABLE);

            logger.info("New users table created or already exists");

        } catch (SQLException e) {
            logger.error("Error while creating users table", e);
            throw new DaoException("Error while creating users table", e);
        }
    }

    public void dropUsersTable() {

        logger.debug("Dropping users table");
        logger.debug("SQL: {}", SQL_DROP_TABLE);

        try (Connection connection = Util.getConnection();
             Statement statement = connection.createStatement()) {

            logger.debug("Connection established");

            statement.executeUpdate(SQL_DROP_TABLE);

            logger.info("Users table dropped or didn't exist");

        } catch (SQLException e) {
            logger.error("Error while dropping users table", e);
            throw new DaoException("Error while dropping users table", e);
        }
    }

    public void saveUser(String name, String lastName, byte age) {

        logger.debug("Saving user {} {} (age {})", name, lastName, age);
        logger.debug("SQL: {}", SQL_INSERT_USER);

        try (Connection connection = Util.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_INSERT_USER)) {

            logger.debug("Connection established");

            preparedStatement.setString(1, name);
            preparedStatement.setString(2, lastName);
            preparedStatement.setByte(3, age);

            preparedStatement.executeUpdate();

            logger.info("User {} {} (age {}) saved", name, lastName, age);

        } catch (SQLException e) {
            logger.error("Error while saving user {} {} (age {})", name, lastName, age, e);
            throw new DaoException("Error while saving user", e);
        }
    }

    public void removeUserById(long id) {

        logger.debug("Removing user with id {}", id);
        logger.debug("SQL: {}", SQL_DELETE_USER);

        try (Connection connection = Util.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_DELETE_USER)) {

            logger.debug("Connection established");

            preparedStatement.setLong(1, id);

            int rows = preparedStatement.executeUpdate();
            if (rows == 1) {
                logger.info("User with id {} was deleted", id);
            } else {
                logger.info("User with id {} not found", id);
            }
        } catch (SQLException e) {
            logger.error("Error while removing user with id {}", id, e);
            throw new DaoException("Error while removing user with id " + id , e);
        }
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();

        logger.debug("Getting all users");
        logger.debug("SQL: {}", SQL_SELECT_ALL_USERS);

        try (Connection connection = Util.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(SQL_SELECT_ALL_USERS)) {

            logger.debug("Connection established");

            while (resultSet.next()) {
                long id = resultSet.getLong("id");
                String name = resultSet.getString("name");
                String lastName = resultSet.getString("lastName");
                byte age = resultSet.getByte("age");

                User user = new User(name, lastName, age);
                user.setId(id);
                users.add(user);

            }
            logger.info("Selected {} users", users.size());
            return users;
        } catch (SQLException e) {
            logger.error("Error while selecting all users", e);
            throw new DaoException("Error while selecting all users", e);
        }
    }

    public void cleanUsersTable() {

        logger.debug("Cleaning users table");
        logger.debug("SQL: {}", SQL_TRUNCATE_TABLE);

        try (Connection connection = Util.getConnection();
             Statement statement = connection.createStatement()) {

            logger.debug("Connection established");

            statement.executeUpdate(SQL_TRUNCATE_TABLE);

            logger.info("Users table truncated");

        } catch (SQLException e) {
            logger.error("Error while cleaning users table", e);
            throw new DaoException("Error while cleaning users table", e);
        }
    }
}
