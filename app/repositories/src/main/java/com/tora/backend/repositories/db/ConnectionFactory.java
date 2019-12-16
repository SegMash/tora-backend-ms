package com.tora.backend.repositories.db;

import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Created by SEGEVM on 12/13/2019.
 */
@Service
public class ConnectionFactory {
    private Connection con=null;

    @PostConstruct
    private void init() {
        String url = "jdbc:postgresql://localhost:5432/postgres";
        String user = "postgres";
        String password = "admin";
        try {
            con = DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }
    public Connection getConnection() {
        return con;
    }

    @PreDestroy
    public void onDestroy() {
        if (con!=null) {
            try {
                con.close();
            } catch (SQLException e) {

            }
        }
    }
}
