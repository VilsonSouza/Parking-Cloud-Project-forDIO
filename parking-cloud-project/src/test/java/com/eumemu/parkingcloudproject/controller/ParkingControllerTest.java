package com.eumemu.parkingcloudproject.controller;

import com.eumemu.parkingcloudproject.controller.dto.ParkingCreateDTO;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"app.security.username=tester", "app.security.password=only-for-tests"})
class ParkingControllerTest  extends AbstractContainerBase{

    @LocalServerPort
    private int randomPort;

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
}
