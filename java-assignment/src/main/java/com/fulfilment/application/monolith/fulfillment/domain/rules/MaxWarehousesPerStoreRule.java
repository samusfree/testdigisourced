package com.fulfilment.application.monolith.fulfillment.domain.rules;

import com.fulfilment.application.monolith.fulfillment.FulfillmentConfig;
import com.fulfilment.application.monolith.fulfillment.domain.exception.MaxWarehousesPerStoreException;

public class MaxWarehousesPerStoreRule implements FulfillmentRule {

  private final FulfillmentConfig config;

  public MaxWarehousesPerStoreRule(FulfillmentConfig config) {
    this.config = config;
  }

  @Override
  public void validate(FulfillmentContext context) {
    if (!context.isWarehouseAlreadyLinkedToStore
        && context.currentDistinctWarehousesForStore >= config.maxWarehousesPerStore()) {
      throw new MaxWarehousesPerStoreException(context.storeId, config.maxWarehousesPerStore());
    }
  }
}
