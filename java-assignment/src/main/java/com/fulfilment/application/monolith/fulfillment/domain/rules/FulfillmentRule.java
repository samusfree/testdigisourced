package com.fulfilment.application.monolith.fulfillment.domain.rules;

public interface FulfillmentRule {
  void validate(FulfillmentContext context);
}
