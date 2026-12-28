package com.eumemu.parkingcloudproject.controller;

import com.eumemu.parkingcloudproject.controller.dto.ParkingCreateDTO;
import com.zaxxer.hikari.HikariDataSource;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"app.security.username=tester", "app.security.password=only-for-tests"})
class ParkingControllerTest  extends AbstractContainerBase{

    @LocalServerPort
    private int randomPort;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private HikariDataSource dataSource;

    @BeforeEach
    public void setUpTest(){
        RestAssured.port = randomPort;
    }

    private RequestSpecification authenticated() {
        return RestAssured.given()
                .auth().preemptive().basic("tester", "only-for-tests");
    }

    private ParkingCreateDTO validCar() {
        var createDTO = new ParkingCreateDTO();
        createDTO.setColor("AMARELO");
        createDTO.setLicense("WRT-5555");
        createDTO.setModel("BRASILIA");
        createDTO.setState("SP");
        return createDTO;
    }

    private String create() {
        return authenticated()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(validCar())
                .post("/parking")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .body("license", Matchers.equalTo("WRT-5555"))
                .body("color", Matchers.equalTo("AMARELO"))
                .extract().path("id");
    }

    @Test
    void listsParkings() {
        authenticated().get("/parking").then().statusCode(HttpStatus.OK.value());
    }

    @Test
    void rejectsRequestWithoutLogin() {
        RestAssured.given().get("/parking").then().statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void rejectsBlankFields() {
        authenticated()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(new ParkingCreateDTO())
                .post("/parking")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void checksOutOnlyOnce() {
        String id = create();

        authenticated().post("/parking/{id}", id).then().statusCode(HttpStatus.OK.value());
        authenticated().post("/parking/{id}", id).then().statusCode(HttpStatus.CONFLICT.value());
    }

    @Test
    void updatesAndDeletes() {
        String id = create();

        authenticated()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(validCar())
                .put("/parking/{id}", id)
                .then()
                .statusCode(HttpStatus.OK.value());
        authenticated().delete("/parking/{id}", id).then().statusCode(HttpStatus.NO_CONTENT.value());
    }

    @Test
    void acceptsOnlyOneOfTwoSimultaneousCheckOuts() {
        for (int round = 0; round < 10; round++) {
            String id = create();
            var start = new CountDownLatch(1);
            var requests = IntStream.range(0, 2)
                    .mapToObj(i -> CompletableFuture.supplyAsync(() -> {
                        try {
                            start.await();
                        } catch (InterruptedException e) {
                            throw new IllegalStateException(e);
                        }
                        return authenticated().post("/parking/{id}", id).statusCode();
                    }))
                    .collect(Collectors.toList());
            start.countDown();

            var statuses = requests.stream().map(CompletableFuture::join).sorted().collect(Collectors.toList());
            assertEquals(List.of(200, 409), statuses);
        }
    }

    /** Banco criado pela versão anterior: coluna bill em ponto flutuante. */
    @Test
    void readsAndChecksOutDataFromPreviousSchema() {
        jdbc.execute("alter table parking alter column bill type double precision");
        // Simula o reinício da aplicação: conexões novas, sem planos em cache.
        dataSource.getHikariPoolMXBean().softEvictConnections();
        jdbc.update("insert into parking (id, license, state, model, color, entry_date, exit_date, bill) "
                + "values ('antigo', 'ABC-1234', 'SP', 'GOL', 'AZUL', now() - interval '2 day', now(), 53)");

        double oldBill = authenticated().get("/parking/{id}", "antigo").then()
                .statusCode(HttpStatus.OK.value())
                .extract().jsonPath().getDouble("bill");
        assertEquals(53.0, oldBill);

        String id = create();
        double newBill = authenticated().post("/parking/{id}", id).then()
                .statusCode(HttpStatus.OK.value())
                .extract().jsonPath().getDouble("bill");
        assertEquals(5.0, newBill);
    }
}
