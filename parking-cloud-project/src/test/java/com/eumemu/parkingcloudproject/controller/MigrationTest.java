package com.eumemu.parkingcloudproject.controller;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MigrationTest extends AbstractContainerBase {

    /** Um banco da versão anterior deve ser migrado sem perder os registros. */
    @Test
    void migratesExistingDatabaseKeepingData() {
        var dataSource = new DriverManagerDataSource(POSTGRE_SQL_CONTAINER.getJdbcUrl(),
                POSTGRE_SQL_CONTAINER.getUsername(), POSTGRE_SQL_CONTAINER.getPassword());
        var jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("create schema legado");
        jdbc.execute("create table legado.parking (id varchar(255) primary key, license varchar(255), "
                + "state varchar(255), model varchar(255), color varchar(255), "
                + "entry_date timestamp, exit_date timestamp, bill double precision)");
        jdbc.update("insert into legado.parking (id, bill) values ('antigo', 53)");

        Flyway.configure()
                .dataSource(dataSource)
                .schemas("legado")
                .baselineOnMigrate(true)
                .baselineVersion("1")
                .load()
                .migrate();

        assertEquals(new BigDecimal("53.00"),
                jdbc.queryForObject("select bill from legado.parking where id = 'antigo'", BigDecimal.class));
    }
}
