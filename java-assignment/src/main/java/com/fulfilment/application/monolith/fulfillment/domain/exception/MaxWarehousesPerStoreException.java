package com.fulfilment.application.monolith.fulfillment.domain.exception;

/** Raised when a store exceeds the maximum allowed distinct warehouses. Maps to HTTP 409. */
public class MaxWarehousesPerStoreException extends FulfillmentException {

  public MaxWarehousesPerStoreException(Long storeId, int maxLimit) {
    super(
        "Store '"
            + storeId
            + "' can be fulfilled by a maximum of "
            + maxLimit
            + " different warehouses");
  }
}
