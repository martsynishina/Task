package jm.task.core.jdbc.util;

import jm.task.core.jdbc.model.User;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.HibernateException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;

@Slf4j
public class Util {

    public static Connection getConnection() throws SQLException {

        String url = DataBaseProperties.getUrl();
        String username = DataBaseProperties.getUsername();
        String password = DataBaseProperties.getPassword();

        if (url == null || username == null || password == null) {
            log.error("Database configuration is not found");
            throw new IllegalStateException("Database configuration is not found");
        }
        return DriverManager.getConnection(url, username, password);
    }

    private static final SessionFactory SESSION_FACTORY;

    static {
        try {
            Configuration configuration = new Configuration();
            Properties properties = new Properties();

            properties.put(Environment.DRIVER, org.postgresql.Driver.class.getName());
            properties.put(Environment.URL, DataBaseProperties.getUrl());
            properties.put(Environment.USER, DataBaseProperties.getUsername());
            properties.put(Environment.PASS, DataBaseProperties.getPassword());
            properties.put(Environment.DIALECT, DataBaseProperties.getHibernateDialect());
            properties.put(Environment.HBM2DDL_AUTO, DataBaseProperties.getHibernateHbm2ddl());

            configuration.setProperties(properties);
            configuration.addAnnotatedClass(User.class);
            SESSION_FACTORY = configuration.buildSessionFactory();

            } catch (HibernateException e) {
                log.error("Unable to create session factory", e);
                throw new IllegalStateException("Unable to create session factory", e);
            }
        }

        public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }
}