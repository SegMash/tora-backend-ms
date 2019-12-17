package com.tora.backend.repositories.core;

import com.tora.backend.repositories.api.ToraRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * Created by SEGEVM on 12/15/2019.
 */
@Component
@Configuration
public class ToraRepositoryConfiguration {
    private static final String DB_SQL="sql";
    private static final String DB_FILES="files";

    @Autowired
    @Qualifier("files") ToraRepository toraRepositoryFiles;

    @Autowired
    @Qualifier("sql") ToraRepository toraRepositorySql;



    @Value("${app.db}")
    String db;

    public ToraRepository getToraRepository() {
        if (DB_SQL.equals(db)) {
            return toraRepositorySql;
        } else {
            return toraRepositoryFiles;
        }
    }
}
