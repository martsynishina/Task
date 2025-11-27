package jm.task.core.jdbc.dao;

import jm.task.core.jdbc.exception.DaoException;
import jm.task.core.jdbc.model.User;
import jm.task.core.jdbc.util.Util;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class UserDaoHibernateImpl implements UserDao {

    private static final Logger logger = LoggerFactory.getLogger(UserDaoHibernateImpl.class);

    private static final String SQL_CREATE_TABLE = "CREATE TABLE IF NOT EXISTS users ("
            + "ID SERIAL PRIMARY KEY, "
            + "name VARCHAR(40) NOT NULL, "
            + "lastName VARCHAR(50) NOT NULL, "
            + "age SMALLINT NOT NULL)";

    private static final String SQL_DROP_TABLE = "DROP TABLE IF EXISTS users";
    private static final String SQL_TRUNCATE_TABLE = "TRUNCATE TABLE users RESTART IDENTITY";

    public UserDaoHibernateImpl() {

    }

    @Override
    public void createUsersTable() {

        logger.debug("Creating new users table");
        logger.debug("SQL: {}", SQL_CREATE_TABLE);

        Transaction tx = null;

        try(Session session = Util.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            session.createNativeQuery(SQL_CREATE_TABLE).executeUpdate();
            tx.commit();
            logger.info("New users table created or already exists");

        } catch (RuntimeException e) {
            if (tx != null && tx.getStatus().canRollback()) {
                try {
                    tx.rollback();
                } catch (RuntimeException rollbackException) {
                    logger.error("Rollback failed", rollbackException);
                }
            }
            logger.error("Error while creating users table", e);
            throw new DaoException("Error while creating users table", e);
        }
    }

    @Override
    public void dropUsersTable() {

        logger.debug("Dropping users table");
        logger.debug("SQL: {}", SQL_DROP_TABLE);

        Transaction tx = null;

        try (Session session = Util.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            session.createNativeQuery(SQL_DROP_TABLE).executeUpdate();
            tx.commit();
            logger.info("Users table dropped or didn't exist");

        } catch (RuntimeException e) {
            if (tx != null && tx.getStatus().canRollback()) {
                try {
                    tx.rollback();
                } catch (RuntimeException rollbackException) {
                    logger.error("Rollback failed", rollbackException);
                }
            }
            logger.error("Error while dropping users table", e);
            throw new DaoException("Error while dropping users table", e);
        }

    }

    @Override
    public void saveUser(String name, String lastName, byte age) {

        logger.debug("Saving user {} {} (age {})", name, lastName, age);

        Transaction tx = null;

        try (Session session = Util.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            User user = new User(name, lastName, age);
            session.persist(user);
            tx.commit();
            logger.info("User {} {} (age {}) saved", name, lastName, age);

        } catch (RuntimeException e) {
            if (tx != null && tx.getStatus().canRollback()) {
                try {
                    tx.rollback();
                } catch (RuntimeException rollbackException) {
                    logger.error("Rollback failed", rollbackException);
                }
            }
            logger.error("Error while saving user {} {} (age {})", name, lastName, age, e);
            throw new DaoException("Error while saving user", e);
        }
    }

    @Override
    public void removeUserById(long id) {

        logger.debug("Removing user with id {}", id);

        Transaction tx = null;

        try (Session session = Util.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            User user = session.get(User.class, id);
            if (user != null) {
                session.delete(user);
                logger.info("User with id {} was deleted", id);
            } else {
                logger.warn("User with id {} not found", id);
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.getStatus().canRollback()) {
                try {
                    tx.rollback();
                } catch (RuntimeException rollbackException) {
                    logger.error("Rollback failed", rollbackException);
                }
            }
            logger.error("Error while removing user with id {}", id, e);
            throw new DaoException("Error while removing user with id " + id, e);
        }
    }

    @Override
    public List<User> getAllUsers() {

        logger.debug("Getting all users");

        Transaction tx = null;

        try (Session session = Util.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            List<User> users = session.createQuery("from User", User.class).list();
            tx.commit();
            logger.info("Selected {} users", users.size());
            return users;
        } catch (RuntimeException e) {
            if (tx != null && tx.getStatus().canRollback()) {
                try {
                    tx.rollback();
                } catch (RuntimeException rollbackException) {
                    logger.error("Rollback failed", rollbackException);
                }
            }
            logger.error("Error while getting all users", e);
            throw new DaoException("Error while getting all users", e);
        }
    }

    @Override
    public void cleanUsersTable() {
        logger.debug("Cleaning users table");
        logger.debug("SQL: {}", SQL_TRUNCATE_TABLE);

        Transaction tx = null;

        try (Session session = Util.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            session.createNativeQuery(SQL_TRUNCATE_TABLE).executeUpdate();
            tx.commit();
            logger.info("Users table truncated");
        } catch (RuntimeException e) {
            if (tx != null && tx.getStatus().canRollback()) {
                try {
                    tx.rollback();
                } catch (RuntimeException rollbackException) {
                    logger.error("Rollback failed", rollbackException);
                }
            }
            logger.error("Error while cleaning users table", e);
            throw new DaoException("Error while cleaning users table", e);
        }
    }
}
