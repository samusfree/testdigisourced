package com.fulfilment.application.monolith.fulfillment.domain.rules;

import com.fulfilment.application.monolith.fulfillment.FulfillmentConfig;
import com.fulfilment.application.monolith.fulfillment.domain.exception.MaxProductsPerWarehouseException;

public class MaxProductsPerWarehouseRule implements FulfillmentRule {

  private final FulfillmentConfig config;

  public MaxProductsPerWarehouseRule(FulfillmentConfig config) {
    this.config = config;
  }

  @Override
  public void validate(FulfillmentContext context) {
    if (!context.isProductAlreadyLinkedToWarehouse
        && context.currentDistinctProductsForWarehouse >= config.maxProductsPerWarehouse()) {
      throw new MaxProductsPerWarehouseException(
          context.businessUnitCode, config.maxProductsPerWarehouse());
    }
  }
}
