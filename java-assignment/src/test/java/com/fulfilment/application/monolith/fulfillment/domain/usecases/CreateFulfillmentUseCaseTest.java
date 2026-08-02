package com.fulfilment.application.monolith.fulfillment.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.fulfillment.FulfillmentConfig;
import com.fulfilment.application.monolith.fulfillment.domain.exception.ActiveWarehouseRequiredException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.FulfillmentAssociationAlreadyExistsException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.FulfillmentNotFoundException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.MaxProductsPerWarehouseException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.MaxWarehousesPerStoreException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.MaxWarehousesPerStoreProductException;
import com.fulfilment.application.monolith.fulfillment.domain.models.Fulfillment;
import com.fulfilment.application.monolith.fulfillment.domain.ports.FulfillmentStore.WarehouseInfo;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CreateFulfillmentUseCaseTest {

  private InMemoryFulfillmentStore store;
  private FulfillmentConfig config;
  private Clock testClock;
  private CreateFulfillmentUseCase useCase;

  @BeforeEach
  void setUp() {
    store = new InMemoryFulfillmentStore();
    config =
        new FulfillmentConfig() {
          @Override
          public int maxWarehousesPerStoreProduct() {
            return 2;
          }

          @Override
          public int maxWarehousesPerStore() {
            return 3;
          }

          @Override
          public int maxProductsPerWarehouse() {
            return 5;
          }
        };
    testClock = Clock.fixed(Instant.parse("2026-08-03T12:00:00Z"), ZoneId.of("UTC"));
    useCase = new CreateFulfillmentUseCase(store, config, testClock);

    // Setup default seed entities in store fake
    store.existingStoreIds.add(1L);
    store.existingStoreIds.add(2L);
    store.existingProductIds.add(10L);
    store.existingProductIds.add(20L);
    store.existingProductIds.add(30L);
    store.existingProductIds.add(40L);
    store.existingProductIds.add(50L);
    store.existingProductIds.add(60L);
    store.warehouses.add(new WarehouseInfo(100L, "MWH.001", true));
    store.warehouses.add(new WarehouseInfo(101L, "MWH.002", true));
    store.warehouses.add(new WarehouseInfo(102L, "MWH.003", true));
    store.warehouses.add(new WarehouseInfo(103L, "MWH.004", true));
    store.warehouses.add(new WarehouseInfo(104L, "MWH.INACTIVE", false));
  }

  @Test
  public void shouldCreateWhenAllValidationsPassWithDeterministicTimestamp() {
    Fulfillment created = useCase.create(1L, 10L, "MWH.001");

    assertNotNull(created);
    assertEquals(1L, created.storeId);
    assertEquals(10L, created.productId);
    assertEquals("MWH.001", created.businessUnitCode);
    assertEquals(1, store.fulfillments.size());
  }

  @Test
  public void shouldRejectWhenStoreNotFound() {
    assertThrows(
        FulfillmentNotFoundException.class, () -> useCase.create(999L, 10L, "MWH.001"));
  }

  @Test
  public void shouldRejectWhenProductNotFound() {
    assertThrows(
        FulfillmentNotFoundException.class, () -> useCase.create(1L, 999L, "MWH.001"));
  }

  @Test
  public void shouldRejectWhenWarehouseNotFound() {
    assertThrows(
        FulfillmentNotFoundException.class, () -> useCase.create(1L, 10L, "MWH.UNKNOWN"));
  }

  @Test
  public void shouldRejectInactiveWarehouse() {
    assertThrows(
        ActiveWarehouseRequiredException.class,
        () -> useCase.create(1L, 10L, "MWH.INACTIVE"));
  }

  @Test
  public void shouldRejectDuplicateAssociation() {
    useCase.create(1L, 10L, "MWH.001");

    assertThrows(
        FulfillmentAssociationAlreadyExistsException.class,
        () -> useCase.create(1L, 10L, "MWH.001"));
  }

  @Test
  public void shouldEnforceMaxWarehousesPerStoreProductLimit() {
    useCase.create(1L, 10L, "MWH.001");
    useCase.create(1L, 10L, "MWH.002"); // Limit is 2

    assertThrows(
        MaxWarehousesPerStoreProductException.class,
        () -> useCase.create(1L, 10L, "MWH.003"));
  }

  @Test
  public void shouldEnforceMaxWarehousesPerStoreLimit() {
    useCase.create(1L, 10L, "MWH.001");
    useCase.create(1L, 20L, "MWH.002");
    useCase.create(1L, 30L, "MWH.003"); // Limit is 3 warehouses per store

    assertThrows(
        MaxWarehousesPerStoreException.class,
        () -> useCase.create(1L, 40L, "MWH.004"));
  }

  @Test
  public void shouldEnforceMaxProductsPerWarehouseLimit() {
    useCase.create(1L, 10L, "MWH.001");
    useCase.create(1L, 20L, "MWH.001");
    useCase.create(1L, 30L, "MWH.001");
    useCase.create(1L, 40L, "MWH.001");
    useCase.create(1L, 50L, "MWH.001"); // Limit is 5 product types per warehouse

    assertThrows(
        MaxProductsPerWarehouseException.class,
        () -> useCase.create(1L, 60L, "MWH.001"));
  }
}
