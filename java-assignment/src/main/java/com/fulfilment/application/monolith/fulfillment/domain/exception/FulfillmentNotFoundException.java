package com.fulfilment.application.monolith.fulfillment.domain.exception;

/** Raised when a store, product, warehouse, or fulfillment association cannot be found. Maps to HTTP 404. */
public class FulfillmentNotFoundException extends FulfillmentException {

  private FulfillmentNotFoundException(String message) {
    super(message);
  }

  public static FulfillmentNotFoundException byStoreId(Long storeId) {
    return new FulfillmentNotFoundException("Store with id '" + storeId + "' was not found");
  }

  public static FulfillmentNotFoundException byProductId(Long productId) {
    return new FulfillmentNotFoundException("Product with id '" + productId + "' was not found");
  }

  public static FulfillmentNotFoundException byBusinessUnitCode(String businessUnitCode) {
    return new FulfillmentNotFoundException(
        "Warehouse with business unit code '" + businessUnitCode + "' was not found");
  }

  public static FulfillmentNotFoundException byId(Long id) {
    return new FulfillmentNotFoundException(
        "Fulfillment association with id '" + id + "' was not found");
  }
}
