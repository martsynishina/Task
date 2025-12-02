package jm.task.core.jdbc.util;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@Slf4j
public class DataBaseProperties {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream inputStream = DataBaseProperties.class.getClassLoader().getResourceAsStream("application.properties")) {

            if (inputStream != null) {
                PROPERTIES.load(inputStream);
            } else {
                log.error("Application.properties is not found");
                throw new IllegalStateException("Application.properties is not found");
            }

        } catch (IOException e) {
            log.error("Cannot load application.properties", e);
            throw new IllegalStateException("Cannot load application.properties", e);
        }
    }

    public static String getUrl() {
        return PROPERTIES.getProperty("db.url");
    }

    public static String getUsername() {
        return PROPERTIES.getProperty("db.username");
    }

    public static String getPassword() {
        return PROPERTIES.getProperty("db.password");
    }

    public static String getHibernateDialect() {
        return PROPERTIES.getProperty("hibernate.dialect");
    }

    public static String getHibernateHbm2ddl() {
        return PROPERTIES.getProperty("hibernate.hbm2ddl");
    }
}
