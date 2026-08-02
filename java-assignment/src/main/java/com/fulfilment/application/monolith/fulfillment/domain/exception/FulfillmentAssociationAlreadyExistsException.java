package com.fulfilment.application.monolith.fulfillment.domain.exception;

/** Raised when a fulfillment association already exists for the given store, product, and warehouse. Maps to HTTP 409. */
public class FulfillmentAssociationAlreadyExistsException extends FulfillmentException {

  public FulfillmentAssociationAlreadyExistsException(
      Long storeId, Long productId, String businessUnitCode) {
    super(
        "Fulfillment association already exists for store '"
            + storeId
            + "', product '"
            + productId
            + "', and warehouse '"
            + businessUnitCode
            + "'");
  }
}
