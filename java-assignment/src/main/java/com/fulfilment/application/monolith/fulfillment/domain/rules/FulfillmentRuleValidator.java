package com.fulfilment.application.monolith.fulfillment.domain.rules;

import com.fulfilment.application.monolith.fulfillment.FulfillmentConfig;
import java.util.List;

public class FulfillmentRuleValidator {

  private final List<FulfillmentRule> rules;

  public FulfillmentRuleValidator(List<FulfillmentRule> rules) {
    this.rules = rules;
  }

  public static FulfillmentRuleValidator createDefault(FulfillmentConfig config) {
    return new FulfillmentRuleValidator(
        List.of(
            new ActiveWarehouseRule(),
            new DuplicateAssociationRule(),
            new MaxWarehousesPerStoreProductRule(config),
            new MaxWarehousesPerStoreRule(config),
            new MaxProductsPerWarehouseRule(config)));
  }

  public void validateAll(FulfillmentContext context) {
    for (FulfillmentRule rule : rules) {
      rule.validate(context);
    }
  }
}
