package com.fulfilment.application.monolith.fulfillment.domain.rules;

import com.fulfilment.application.monolith.fulfillment.domain.exception.FulfillmentAssociationAlreadyExistsException;

public class DuplicateAssociationRule implements FulfillmentRule {

  @Override
  public void validate(FulfillmentContext context) {
    if (context.isDuplicate) {
      throw new FulfillmentAssociationAlreadyExistsException(
          context.storeId, context.productId, context.businessUnitCode);
    }
  }
}
