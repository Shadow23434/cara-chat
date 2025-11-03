package com.chat.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;

public class DAO {
    private Connection con;

    public DAO() {
        try {
            Properties props = new Properties();
            InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties");
            if (input != null) {
                props.load(input);
                String url = props.getProperty("jdbcUrl");
                String user = props.getProperty("username");
                String password = props.getProperty("password");
                String driverClass = props.getProperty("driverClass");
                if (driverClass != null) {
                    Class.forName(driverClass);
                }
                con = DriverManager.getConnection(url, user, password);
            } else {
                throw new IOException("db.properties not found");
            }
        } catch (IOException | SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public Connection getConnection() {
        return con;
    }
}
