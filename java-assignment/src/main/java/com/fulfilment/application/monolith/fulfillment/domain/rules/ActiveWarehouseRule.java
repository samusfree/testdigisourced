package com.fulfilment.application.monolith.fulfillment.domain.rules;

import com.fulfilment.application.monolith.fulfillment.domain.exception.ActiveWarehouseRequiredException;

public class ActiveWarehouseRule implements FulfillmentRule {

  @Override
  public void validate(FulfillmentContext context) {
    if (!context.isWarehouseActive) {
      throw new ActiveWarehouseRequiredException(context.businessUnitCode);
    }
  }
}
