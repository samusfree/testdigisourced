package com.fulfilment.application.monolith.fulfillment.domain.exception;

/** Raised when a product exceeds the maximum allowed warehouses per store. Maps to HTTP 409. */
public class MaxWarehousesPerStoreProductException extends FulfillmentException {

  public MaxWarehousesPerStoreProductException(Long productId, int maxLimit) {
    super(
        "Product '"
            + productId
            + "' can be fulfilled by a maximum of "
            + maxLimit
            + " different warehouses per store");
  }
}
