package com.fulfilment.application.monolith.fulfillment.domain.exception;

/** Raised when a warehouse exceeds the maximum allowed distinct product types. Maps to HTTP 409. */
public class MaxProductsPerWarehouseException extends FulfillmentException {

  public MaxProductsPerWarehouseException(String businessUnitCode, int maxLimit) {
    super(
        "Warehouse '"
            + businessUnitCode
            + "' can store maximally "
            + maxLimit
            + " types of products");
  }
}
