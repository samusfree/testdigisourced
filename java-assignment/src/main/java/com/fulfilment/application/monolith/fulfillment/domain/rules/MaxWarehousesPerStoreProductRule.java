package com.fulfilment.application.monolith.fulfillment.domain.rules;

import com.fulfilment.application.monolith.fulfillment.FulfillmentConfig;
import com.fulfilment.application.monolith.fulfillment.domain.exception.MaxWarehousesPerStoreProductException;

public class MaxWarehousesPerStoreProductRule implements FulfillmentRule {

  private final FulfillmentConfig config;

  public MaxWarehousesPerStoreProductRule(FulfillmentConfig config) {
    this.config = config;
  }

  @Override
  public void validate(FulfillmentContext context) {
    if (!context.isWarehouseAlreadyLinkedToStoreProduct
        && context.currentDistinctWarehousesForStoreProduct
            >= config.maxWarehousesPerStoreProduct()) {
      throw new MaxWarehousesPerStoreProductException(
          context.productId, config.maxWarehousesPerStoreProduct());
    }
  }
}
