package jm.task.core.jdbc.util;

import jm.task.core.jdbc.model.User;
import org.hibernate.HibernateException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;

public class Util {

    private static final Logger logger = LoggerFactory.getLogger(Util.class);

    private static SessionFactory sessionFactory;

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream inputStream = Util.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (inputStream != null) {
                PROPERTIES.load(inputStream);
            } else {
                logger.error("application.properties is not found");
                throw new IllegalStateException("application.properties is not found");
            }
        } catch (IOException e) {
            logger.error("Cannot load application.properties", e);
            throw new IllegalStateException("Cannot load application.properties", e);
        }
    }

    private static final String URL = PROPERTIES.getProperty("db.url");
    private static final String USERNAME = PROPERTIES.getProperty("db.username");
    private static final String PASSWORD = PROPERTIES.getProperty("db.password");

    public static Connection getConnection() throws SQLException {
        if (URL == null || USERNAME == null || PASSWORD == null) {
            logger.error("Database configuration is not found");
            throw new IllegalStateException("Database configuration is not found");
        }
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                Configuration configuration = new Configuration();
                Properties properties = new Properties();

                properties.put(Environment.DRIVER, org.postgresql.Driver.class.getName());
                properties.put(Environment.URL, PROPERTIES.getProperty("db.url"));
                properties.put(Environment.USER, PROPERTIES.getProperty("db.username"));
                properties.put(Environment.PASS, PROPERTIES.getProperty("db.password"));
                properties.put(Environment.DIALECT, "org.hibernate.dialect.PostgreSQL95Dialect");
                properties.put(Environment.HBM2DDL_AUTO, "none");

                configuration.setProperties(properties);
                configuration.addAnnotatedClass(User.class);
                sessionFactory = configuration.buildSessionFactory();

            } catch (HibernateException e) {
                logger.error("Unable to create session factory", e);
                throw new IllegalStateException("Unable to create session factory", e);
            }
        }
        return sessionFactory;
    }
}