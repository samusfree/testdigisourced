package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.hasItem;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class WarehouseEndpointTest {

  private static final String PATH = "warehouse";

  @Test
  public void shouldCreateAndRejectDuplicate() {
    // Create at AMSTERDAM-002 (empty of seed data): 30 <= max capacity 75.
    given()
        .contentType(ContentType.JSON)
        .body("{\"businessUnitCode\":\"MWH.500\",\"location\":\"AMSTERDAM-002\",\"capacity\":30,\"stock\":5}")
        .when()
        .post(PATH)
        .then()
        .statusCode(201)
        .body("id", notNullValue())
        .body("businessUnitCode", is("MWH.500"))
        .body("status", is("ACTIVE"));

    // Same business unit code again -> 409.
    given()
        .contentType(ContentType.JSON)
        .body("{\"businessUnitCode\":\"MWH.500\",\"location\":\"AMSTERDAM-002\",\"capacity\":10,\"stock\":1}")
        .when()
        .post(PATH)
        .then()
        .statusCode(409);
  }

  @Test
  public void shouldGetSeededWarehouseByInternalId() {
    // Seeded MWH.001 has internal id 1; response exposes both id and businessUnitCode.
    given()
        .when()
        .get(PATH + "/1")
        .then()
        .statusCode(200)
        .body("id", is("1"))
        .body("businessUnitCode", is("MWH.001"));
  }

  @Test
  public void shouldReject400OnInvalidLocation() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"businessUnitCode\":\"MWH.501\",\"location\":\"NOWHERE-001\",\"capacity\":10,\"stock\":1}")
        .when()
        .post(PATH)
        .then()
        .statusCode(400);
  }

  @Test
  public void shouldReturn404WhenGettingUnknownWarehouse() {
    given().when().get(PATH + "/99999").then().statusCode(404);
  }

  @Test
  public void shouldArchiveWarehouse() {
    // Archive the seeded TILBURG warehouse (internal id 3).
    given().when().delete(PATH + "/3").then().statusCode(204);

    // Soft delete: still retrievable by id as history, now ARCHIVED.
    given().when().get(PATH + "/3").then().statusCode(200).body("status", is("ARCHIVED"));

    // But it drops off the active list.
    given()
        .when()
        .get(PATH)
        .then()
        .statusCode(200)
        .body("businessUnitCode", not(hasItem("MWH.023")));
  }

  @Test
  public void shouldReplaceWarehouse() {
    // Seed MWH.012 lives at AMSTERDAM-001 with stock 5; replacement must match stock and stay in area.
    given()
        .contentType(ContentType.JSON)
        .body("{\"businessUnitCode\":\"ignored\",\"location\":\"AMSTERDAM-001\",\"capacity\":60,\"stock\":5}")
        .when()
        .post(PATH + "/MWH.012/replacement")
        .then()
        .statusCode(200)
        .body("businessUnitCode", is("MWH.012"))
        .body("capacity", is(60))
        .body("status", is("ACTIVE"));
  }
}
