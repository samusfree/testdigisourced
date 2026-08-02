package com.fulfilment.application.monolith.fulfillment.domain.exception;

/** Raised when a non-ACTIVE warehouse is targeted for fulfillment association. Maps to HTTP 400. */
public class ActiveWarehouseRequiredException extends FulfillmentException {

  public ActiveWarehouseRequiredException(String businessUnitCode) {
    super("Warehouse '" + businessUnitCode + "' is not ACTIVE and cannot be assigned");
  }
}
