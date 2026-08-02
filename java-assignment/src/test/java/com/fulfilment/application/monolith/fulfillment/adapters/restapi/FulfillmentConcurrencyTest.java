package com.fulfilment.application.monolith.fulfillment.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class FulfillmentConcurrencyTest {

  private static final String PATH = "fulfillment";

  @Test
  public void testConcurrentRequestsRespectPessimisticLockingAndLimits() throws Exception {
    int numberOfThreads = 8;
    ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
    CountDownLatch readyLatch = new CountDownLatch(numberOfThreads);
    CountDownLatch startLatch = new CountDownLatch(1);

    List<Integer> statusCodes = Collections.synchronizedList(new ArrayList<>());
    String[] warehouseCodes = {"MWH.001", "MWH.012", "MWH.023"};

    for (int i = 0; i < numberOfThreads; i++) {
      final String warehouseCode = warehouseCodes[i % warehouseCodes.length];
      executor.submit(
          () -> {
            readyLatch.countDown();
            try {
              startLatch.await(); // Synchronize all threads to fire simultaneously
              int code =
                  given()
                      .contentType(ContentType.JSON)
                      .body(
                          "{\"storeId\":1,\"productId\":1,\"businessUnitCode\":\""
                              + warehouseCode
                              + "\"}")
                      .when()
                      .post(PATH)
                      .then()
                      .extract()
                      .statusCode();
              statusCodes.add(code);
            } catch (Exception e) {
              statusCodes.add(500);
            }
          });
    }

    readyLatch.await(5, TimeUnit.SECONDS);
    startLatch.countDown(); // Release all threads concurrently!
    executor.shutdown();
    executor.awaitTermination(10, TimeUnit.SECONDS);

    // Filter successful 201 Created responses
    long createdCount = statusCodes.stream().filter(code -> code == 201).count();
    long conflictCount = statusCodes.stream().filter(code -> code == 409).count();

    // Limit is max 2 warehouses per (store, product).
    // Under concurrent execution, pessimistic locking ensures at most 2 creations succeed.
    assertEquals(
        2,
        createdCount,
        "Exactly 2 concurrent creation requests should succeed (limit is 2)");
    assertEquals(
        numberOfThreads - 2,
        conflictCount,
        "Remaining concurrent requests should fail with 409 Conflict due to limit rules");

    // Cleanup created test associations
    List<Integer> createdIds =
        given()
            .when()
            .get(PATH + "?storeId=1")
            .then()
            .extract()
            .path("id");
    if (createdIds != null) {
      for (Integer id : createdIds) {
        given().when().delete(PATH + "/" + id);
      }
    }
  }
}
