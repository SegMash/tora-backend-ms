package com.tora.backend.repositories.db;

import com.tora.backend.common.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Created by SEGEVM on 12/13/2019.
 */
@Component
public class ConnectionFactory {
    private final String URL_PATTERN="jdbc:postgresql://%s:%d/postgres";
    private Connection con=null;
    private final Config config;
    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public ConnectionFactory(final Config config) {
        this.config=config;
    }

    @PostConstruct
    private void init() {
        String url = String.format(URL_PATTERN,config.getDbHost(),config.getDbPort());
        String user = config.getDbUserName();
        String password = config.getDbPassword();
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
                logger.info("Close DB Connection!!!");
                con.close();
            } catch (SQLException e) {

            }
        }
    }
}
