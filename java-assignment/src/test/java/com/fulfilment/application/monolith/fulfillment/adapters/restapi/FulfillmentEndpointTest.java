package com.fulfilment.application.monolith.fulfillment.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.util.List;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class FulfillmentEndpointTest {

  private static final String PATH = "fulfillment";
  private static Integer createdAssociationId;

  @Test
  @Order(1)
  public void shouldCreateFulfillmentAssociationSuccessfully() {
    // Store 2, Product 2 (KALLAX), Warehouse MWH.001
    createdAssociationId =
        given()
            .contentType(ContentType.JSON)
            .body("{\"storeId\":2,\"productId\":2,\"businessUnitCode\":\"MWH.001\"}")
            .when()
            .post(PATH)
            .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("storeId", is(2))
            .body("productId", is(2))
            .body("businessUnitCode", is("MWH.001"))
            .extract()
            .path("id");
  }

  @Test
  @Order(2)
  public void shouldRejectDuplicateAssociation() {
    // Duplicate: Store 2, Product 2, Warehouse MWH.001
    given()
        .contentType(ContentType.JSON)
        .body("{\"storeId\":2,\"productId\":2,\"businessUnitCode\":\"MWH.001\"}")
        .when()
        .post(PATH)
        .then()
        .statusCode(409);
  }

  @Test
  @Order(3)
  public void shouldReturn404WhenStoreNotFound() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"storeId\":9999,\"productId\":2,\"businessUnitCode\":\"MWH.001\"}")
        .when()
        .post(PATH)
        .then()
        .statusCode(404);
  }

  @Test
  @Order(4)
  public void shouldReturn404WhenProductNotFound() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"storeId\":2,\"productId\":9999,\"businessUnitCode\":\"MWH.001\"}")
        .when()
        .post(PATH)
        .then()
        .statusCode(404);
  }

  @Test
  @Order(5)
  public void shouldReturn404WhenWarehouseNotFound() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"storeId\":2,\"productId\":2,\"businessUnitCode\":\"MWH.NONEXISTENT\"}")
        .when()
        .post(PATH)
        .then()
        .statusCode(404);
  }

  @Test
  @Order(6)
  public void shouldReturn400WhenPayloadInvalid() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"storeId\":2}")
        .when()
        .post(PATH)
        .then()
        .statusCode(400);
  }

  @Test
  @Order(7)
  public void shouldEnforceMax2WarehousesPerStoreProductLimit() {
    // Link 2nd warehouse (MWH.012) to (Store 2, Product 2) -> 201 Created (at limit of 2)
    given()
        .contentType(ContentType.JSON)
        .body("{\"storeId\":2,\"productId\":2,\"businessUnitCode\":\"MWH.012\"}")
        .when()
        .post(PATH)
        .then()
        .statusCode(201);

    // Create a 3rd active warehouse first (MWH.099) at location AMSTERDAM-001
    given()
        .contentType(ContentType.JSON)
        .body("{\"businessUnitCode\":\"MWH.099\",\"location\":\"AMSTERDAM-001\",\"capacity\":30,\"stock\":5}")
        .when()
        .post("warehouse")
        .then()
        .statusCode(201);

    // Attempting to link 3rd warehouse (MWH.099) to (Store 2, Product 2) -> 409 Conflict (limit is 2)
    given()
        .contentType(ContentType.JSON)
        .body("{\"storeId\":2,\"productId\":2,\"businessUnitCode\":\"MWH.099\"}")
        .when()
        .post(PATH)
        .then()
        .statusCode(409);
  }

  @Test
  @Order(8)
  public void shouldListAndGetFulfillmentAssociations() {
    given()
        .when()
        .get(PATH + "?storeId=2")
        .then()
        .statusCode(200)
        .body("size()", greaterThanOrEqualTo(2));

    given()
        .when()
        .get(PATH + "/" + createdAssociationId)
        .then()
        .statusCode(200)
        .body("id", is(createdAssociationId))
        .body("storeId", is(2));
  }

  @Test
  @Order(9)
  public void shouldDeleteFulfillmentAssociation() {
    // Delete association created in Order(1)
    given().when().delete(PATH + "/" + createdAssociationId).then().statusCode(204);

    // Verification: getting deleted association returns 404
    given().when().get(PATH + "/" + createdAssociationId).then().statusCode(404);
  }

  @Test
  @Order(99)
  public void cleanupAllAssociations() {
    List<Integer> ids =
        given()
            .when()
            .get(PATH)
            .then()
            .extract()
            .path("id");
    if (ids != null) {
      for (Integer id : ids) {
        given().when().delete(PATH + "/" + id);
      }
    }
  }
}
