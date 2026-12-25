package com.kirieshka.utils;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import static java.lang.Class.forName;

public final class DatabaseConnection {
    private static final String URL;

    static {
        Properties props = new Properties();
        try(InputStream is = DatabaseConnection.class
                .getClassLoader()
                .getResourceAsStream("db.properties")){
            if(is == null) {
                throw  new RuntimeException("db.properties  не найден в classpath");
            }
            props.load(is);

            URL = props.getProperty("db.url");

            String driver =  props.getProperty("db.driver");
            if(driver != null && !driver.isBlank())
            {
                Class.forName("org.sqlite.JDBC");
            }

        }
        catch (IOException | ClassNotFoundException e)
        {
            throw new RuntimeException("Ошибка при загрузке конфигурации БД", e);
        }

    }
    public static Connection getConnection() throws SQLException
    {
        return DriverManager.getConnection(URL);
    }
}
