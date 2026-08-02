package com.fulfilment.application.monolith.fulfillment.domain.exception;

/** Raised when a request payload is missing required fields or has invalid parameters. Maps to HTTP 400. */
public class InvalidFulfillmentRequestException extends FulfillmentException {

  public InvalidFulfillmentRequestException(String message) {
    super(message);
  }
}
