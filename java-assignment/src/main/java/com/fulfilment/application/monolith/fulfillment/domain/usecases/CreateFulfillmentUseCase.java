package com.fulfilment.application.monolith.fulfillment.domain.usecases;

import com.fulfilment.application.monolith.fulfillment.FulfillmentConfig;
import com.fulfilment.application.monolith.fulfillment.domain.exception.ActiveWarehouseRequiredException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.FulfillmentNotFoundException;
import com.fulfilment.application.monolith.fulfillment.domain.models.Fulfillment;
import com.fulfilment.application.monolith.fulfillment.domain.ports.CreateFulfillmentOperation;
import com.fulfilment.application.monolith.fulfillment.domain.ports.FulfillmentStore;
import com.fulfilment.application.monolith.fulfillment.domain.ports.FulfillmentStore.WarehouseInfo;
import com.fulfilment.application.monolith.fulfillment.domain.rules.FulfillmentContext;
import com.fulfilment.application.monolith.fulfillment.domain.rules.FulfillmentRuleValidator;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class CreateFulfillmentUseCase implements CreateFulfillmentOperation {

  private final FulfillmentStore fulfillmentStore;
  private final FulfillmentRuleValidator validator;

  @Inject
  public CreateFulfillmentUseCase(FulfillmentStore fulfillmentStore, FulfillmentConfig config) {
    this(fulfillmentStore, FulfillmentRuleValidator.createDefault(config));
  }

  public CreateFulfillmentUseCase(
      FulfillmentStore fulfillmentStore, FulfillmentRuleValidator validator) {
    this.fulfillmentStore = fulfillmentStore;
    this.validator = validator;
  }

  @Override
  public Fulfillment create(Long storeId, Long productId, String businessUnitCode) {
    // 1. Store must exist
    if (!fulfillmentStore.storeExists(storeId)) {
      throw FulfillmentNotFoundException.byStoreId(storeId);
    }

    // 2. Product must exist
    if (!fulfillmentStore.productExists(productId)) {
      throw FulfillmentNotFoundException.byProductId(productId);
    }

    // 3. Warehouse must exist
    WarehouseInfo warehouse =
        fulfillmentStore.findActiveWarehouseByBusinessUnitCode(businessUnitCode);
    if (warehouse == null) {
      throw FulfillmentNotFoundException.byBusinessUnitCode(businessUnitCode);
    }

    // 4. Warehouse must be ACTIVE
    if (!warehouse.active) {
      throw new ActiveWarehouseRequiredException(businessUnitCode);
    }

    // 5. Aggregate root locks (Store first, then Warehouse) to serialize concurrent requests
    fulfillmentStore.lockStore(storeId);
    fulfillmentStore.lockWarehouse(warehouse.id);

    // 6. Gather state flags and distinct counts for pure rule validation
    boolean isDuplicate = fulfillmentStore.existsAssociation(storeId, productId, warehouse.id);
    long countWhForStoreProd =
        fulfillmentStore.countDistinctWarehousesByStoreAndProduct(storeId, productId);
    long countWhForStore = fulfillmentStore.countDistinctWarehousesByStore(storeId);
    long countProdForWh = fulfillmentStore.countDistinctProductsByWarehouse(warehouse.id);

    boolean isWhAlreadyLinkedToStoreProd =
        fulfillmentStore.isWarehouseLinkedToStoreProduct(storeId, productId, warehouse.id);
    boolean isWhAlreadyLinkedToStore =
        fulfillmentStore.isWarehouseLinkedToStore(storeId, warehouse.id);
    boolean isProdAlreadyLinkedToWh =
        fulfillmentStore.isProductLinkedToWarehouse(productId, warehouse.id);

    FulfillmentContext context =
        new FulfillmentContext(
            storeId,
            productId,
            warehouse.id,
            businessUnitCode,
            warehouse.active,
            isDuplicate,
            countWhForStoreProd,
            countWhForStore,
            countProdForWh,
            isWhAlreadyLinkedToStoreProd,
            isWhAlreadyLinkedToStore,
            isProdAlreadyLinkedToWh);

    // 7. Validate all specification rules via pure Java validator engine
    validator.validateAll(context);

    // All validations passed: create association
    return fulfillmentStore.create(storeId, productId, warehouse.id, businessUnitCode);
  }
}
