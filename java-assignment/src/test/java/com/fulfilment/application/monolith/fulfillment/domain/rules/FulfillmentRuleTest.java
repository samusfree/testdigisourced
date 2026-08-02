package com.fulfilment.application.monolith.fulfillment.domain.rules;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.fulfillment.FulfillmentConfig;
import com.fulfilment.application.monolith.fulfillment.domain.exception.ActiveWarehouseRequiredException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.FulfillmentAssociationAlreadyExistsException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.MaxProductsPerWarehouseException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.MaxWarehousesPerStoreException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.MaxWarehousesPerStoreProductException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FulfillmentRuleTest {

  private FulfillmentConfig config;

  @BeforeEach
  void setUp() {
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
  }

  @Test
  void activeWarehouseRule_validatesActiveWarehouse() {
    ActiveWarehouseRule rule = new ActiveWarehouseRule();

    FulfillmentContext activeContext =
        createContext(true, false, 0, 0, 0, false, false, false);
    assertDoesNotThrow(() -> rule.validate(activeContext));

    FulfillmentContext inactiveContext =
        createContext(false, false, 0, 0, 0, false, false, false);
    assertThrows(
        ActiveWarehouseRequiredException.class, () -> rule.validate(inactiveContext));
  }

  @Test
  void duplicateAssociationRule_rejectsDuplicates() {
    DuplicateAssociationRule rule = new DuplicateAssociationRule();

    FulfillmentContext nonDuplicate =
        createContext(true, false, 0, 0, 0, false, false, false);
    assertDoesNotThrow(() -> rule.validate(nonDuplicate));

    FulfillmentContext duplicate =
        createContext(true, true, 0, 0, 0, false, false, false);
    assertThrows(
        FulfillmentAssociationAlreadyExistsException.class, () -> rule.validate(duplicate));
  }

  @Test
  void maxWarehousesPerStoreProductRule_enforcesLimit() {
    MaxWarehousesPerStoreProductRule rule =
        new MaxWarehousesPerStoreProductRule(config);

    // 1 warehouse linked, limit is 2 -> OK
    FulfillmentContext underLimit =
        createContext(true, false, 1, 0, 0, false, false, false);
    assertDoesNotThrow(() -> rule.validate(underLimit));

    // 2 warehouses linked, new warehouse -> conflict
    FulfillmentContext atLimitNewWh =
        createContext(true, false, 2, 0, 0, false, false, false);
    assertThrows(
        MaxWarehousesPerStoreProductException.class, () -> rule.validate(atLimitNewWh));

    // 2 warehouses linked, but this warehouse is already linked to this (store, product) -> OK
    FulfillmentContext atLimitSameWh =
        createContext(true, false, 2, 0, 0, true, false, false);
    assertDoesNotThrow(() -> rule.validate(atLimitSameWh));
  }

  @Test
  void maxWarehousesPerStoreRule_enforcesLimit() {
    MaxWarehousesPerStoreRule rule = new MaxWarehousesPerStoreRule(config);

    // 2 warehouses for store, limit is 3 -> OK
    FulfillmentContext underLimit =
        createContext(true, false, 0, 2, 0, false, false, false);
    assertDoesNotThrow(() -> rule.validate(underLimit));

    // 3 warehouses for store, new warehouse -> conflict
    FulfillmentContext atLimitNewWh =
        createContext(true, false, 0, 3, 0, false, false, false);
    assertThrows(
        MaxWarehousesPerStoreException.class, () -> rule.validate(atLimitNewWh));

    // 3 warehouses for store, but this warehouse is already linked to store -> OK
    FulfillmentContext atLimitSameWh =
        createContext(true, false, 0, 3, 0, false, true, false);
    assertDoesNotThrow(() -> rule.validate(atLimitSameWh));
  }

  @Test
  void maxProductsPerWarehouseRule_enforcesLimit() {
    MaxProductsPerWarehouseRule rule = new MaxProductsPerWarehouseRule(config);

    // 4 products for warehouse, limit is 5 -> OK
    FulfillmentContext underLimit =
        createContext(true, false, 0, 0, 4, false, false, false);
    assertDoesNotThrow(() -> rule.validate(underLimit));

    // 5 products for warehouse, new product -> conflict
    FulfillmentContext atLimitNewProd =
        createContext(true, false, 0, 0, 5, false, false, false);
    assertThrows(
        MaxProductsPerWarehouseException.class, () -> rule.validate(atLimitNewProd));

    // 5 products for warehouse, but this product is already linked to warehouse -> OK
    FulfillmentContext atLimitSameProd =
        createContext(true, false, 0, 0, 5, false, false, true);
    assertDoesNotThrow(() -> rule.validate(atLimitSameProd));
  }

  @Test
  void validator_executesAllRules() {
    FulfillmentRuleValidator validator = FulfillmentRuleValidator.createDefault(config);

    FulfillmentContext validContext =
        createContext(true, false, 1, 2, 4, false, false, false);
    assertDoesNotThrow(() -> validator.validateAll(validContext));

    FulfillmentContext invalidContext =
        createContext(false, false, 1, 2, 4, false, false, false);
    assertThrows(
        ActiveWarehouseRequiredException.class, () -> validator.validateAll(invalidContext));
  }

  private FulfillmentContext createContext(
      boolean isWarehouseActive,
      boolean isDuplicate,
      long currentWhForStoreProd,
      long currentWhForStore,
      long currentProdForWh,
      boolean isWhAlreadyLinkedToStoreProd,
      boolean isWhAlreadyLinkedToStore,
      boolean isProdAlreadyLinkedToWh) {
    return new FulfillmentContext(
        1L,
        10L,
        100L,
        "MWH-001",
        isWarehouseActive,
        isDuplicate,
        currentWhForStoreProd,
        currentWhForStore,
        currentProdForWh,
        isWhAlreadyLinkedToStoreProd,
        isWhAlreadyLinkedToStore,
        isProdAlreadyLinkedToWh);
  }
}
