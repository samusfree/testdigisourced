package com.fulfilment.application.monolith.fulfillment.domain.ports;

import com.fulfilment.application.monolith.fulfillment.domain.models.Fulfillment;

public interface CreateFulfillmentOperation {
  Fulfillment create(Long storeId, Long productId, String businessUnitCode);
}
