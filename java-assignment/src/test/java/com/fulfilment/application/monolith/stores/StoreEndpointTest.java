package com.fulfilment.application.monolith.stores;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

/**
 * Regression coverage for the Store endpoints after moving legacy synchronization to a post-commit
 * CDI event. Verifies the standard CRUD flow still succeeds; the post-commit propagation itself is
 * guaranteed by {@code @Observes(during = AFTER_SUCCESS)} in {@link StoreLegacySyncObserver}.
 */
@QuarkusTest
public class StoreEndpointTest {

  private static final String PATH = "store";

  @Test
  public void shouldCreateAndUpdateStore() {
    // Create.
    Integer id =
        given()
            .contentType(ContentType.JSON)
            .body("{\"name\":\"NORDLI\",\"quantityProductsInStock\":7}")
            .when()
            .post(PATH)
            .then()
            .statusCode(201)
            .body("name", is("NORDLI"))
            .extract()
            .path("id");

    // Update.
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"NORDLI-2\",\"quantityProductsInStock\":9}")
        .when()
        .put(PATH + "/" + id)
        .then()
        .statusCode(200)
        .body("name", is("NORDLI-2"))
        .body("quantityProductsInStock", is(9));
  }
}
