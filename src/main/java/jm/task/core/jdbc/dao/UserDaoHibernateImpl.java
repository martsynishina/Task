package jm.task.core.jdbc.dao;

import jm.task.core.jdbc.exception.DataBaseException;
import jm.task.core.jdbc.exception.ErrorTypes;
import jm.task.core.jdbc.model.User;
import jm.task.core.jdbc.util.Util;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

@Slf4j
@NoArgsConstructor
public class UserDaoHibernateImpl implements UserDao {

    private static final String SQL_CREATE_TABLE = "CREATE TABLE IF NOT EXISTS users ("
            + "ID SERIAL PRIMARY KEY, "
            + "name VARCHAR(40) NOT NULL, "
            + "lastName VARCHAR(50) NOT NULL, "
            + "age SMALLINT NOT NULL)";

    private static final String SQL_DROP_TABLE = "DROP TABLE IF EXISTS users";
    private static final String SQL_TRUNCATE_TABLE = "TRUNCATE TABLE users RESTART IDENTITY";

    @Override
    public void createUsersTable() {

        log.debug("Creating new users table");

        Transaction tx = null;

        try(Session session = Util.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            session.createNativeQuery(SQL_CREATE_TABLE).executeUpdate();
            tx.commit();
            log.info("New users table created or already exists");

        } catch (RuntimeException e) {
            if (tx != null && tx.getStatus().canRollback()) {
                try {
                    tx.rollback();
                } catch (RuntimeException rollbackException) {
                    log.error("Rollback failed", rollbackException);
                }
            }
            log.error("Error while creating users table", e);
            throw new DataBaseException(ErrorTypes.CREATE_TABLE_ERROR, "Error while creating users table", e);
        }
    }

    @Override
    public void dropUsersTable() {

        log.debug("Dropping users table");

        Transaction tx = null;

        try (Session session = Util.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            session.createNativeQuery(SQL_DROP_TABLE).executeUpdate();
            tx.commit();
            log.info("Users table dropped or didn't exist");

        } catch (RuntimeException e) {
            if (tx != null && tx.getStatus().canRollback()) {
                try {
                    tx.rollback();
                } catch (RuntimeException rollbackException) {
                    log.error("Rollback failed", rollbackException);
                }
            }
            log.error("Error while dropping users table", e);
            throw new DataBaseException(ErrorTypes.DROP_TABLE_ERROR, "Error while dropping users table", e);
        }

    }

    @Override
    public void saveUser(String name, String lastName, byte age) {

        log.debug("Saving user {} {} (age {})", name, lastName, age);

        Transaction tx = null;

        try (Session session = Util.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            User user = new User(name, lastName, age);
            session.persist(user);
            tx.commit();
            log.info("User {} {} (age {}) saved", name, lastName, age);

        } catch (RuntimeException e) {
            if (tx != null && tx.getStatus().canRollback()) {
                try {
                    tx.rollback();
                } catch (RuntimeException rollbackException) {
                    log.error("Rollback failed", rollbackException);
                }
            }
            log.error("Error while saving user {} {} (age {})", name, lastName, age, e);
            throw new DataBaseException(ErrorTypes.SAVE_USER_ERROR, "Error while saving user", e);
        }
    }

    @Override
    public void removeUserById(long id) {

        log.debug("Removing user with id {}", id);

        Transaction tx = null;

        try (Session session = Util.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            int rows = session.createQuery("delete from User where id = :id").setParameter("id", id).executeUpdate();
            tx.commit();

            if (rows > 0) {
                log.info("User with id {} was deleted", id);
            } else {
                log.info("User with id {} not found", id);
            }
        } catch (RuntimeException e) {
            if (tx != null && tx.getStatus().canRollback()) {
                try {
                    tx.rollback();
                } catch (RuntimeException rollbackException) {
                    log.error("Rollback failed", rollbackException);
                }
            }
            log.error("Error while removing user with id {}", id, e);
            throw new DataBaseException(ErrorTypes.REMOVE_USER_ERROR, "Error while removing user with id " + id, e);
        }
    }

    @Override
    public List<User> getAllUsers(int page, int size) {

        if (page < 1 || size < 1) {
            throw new IllegalStateException("Page and size must be >= 1");
        }

        int offset = (page - 1) * size;
        log.debug("Getting all users");
        Transaction tx = null;

        try (Session session = Util.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            List<User> users = session.createQuery("from User", User.class).setFirstResult(offset).setMaxResults(size).list();
            tx.commit();
            log.info("Selected {} users, {} page", users.size(), page);
            return users;
        } catch (RuntimeException e) {
            if (tx != null && tx.getStatus().canRollback()) {
                try {
                    tx.rollback();
                } catch (RuntimeException rollbackException) {
                    log.error("Rollback failed", rollbackException);
                }
            }
            log.error("Error while getting all users", e);
            throw new DataBaseException(ErrorTypes.GET_USERS_ERROR, "Error while getting all users", e);
        }
    }

    @Override
    public void cleanUsersTable() {
        log.debug("Cleaning users table");

        Transaction tx = null;

        try (Session session = Util.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            session.createNativeQuery(SQL_TRUNCATE_TABLE).executeUpdate();
            tx.commit();
            log.info("Users table truncated");
        } catch (RuntimeException e) {
            if (tx != null && tx.getStatus().canRollback()) {
                try {
                    tx.rollback();
                } catch (RuntimeException rollbackException) {
                    log.error("Rollback failed", rollbackException);
                }
            }
            log.error("Error while cleaning users table", e);
            throw new DataBaseException(ErrorTypes.CLEAN_TABLE_ERROR, "Error while cleaning users table", e);
        }
    }
}
