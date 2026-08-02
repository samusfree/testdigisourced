package com.fulfilment.application.monolith.fulfillment.domain.exception;

/**
 * Base type for all fulfillment domain errors. Lives in the domain layer and carries no HTTP/JAX-RS
 * concerns; the REST adapter is responsible for mapping each subtype to a status code.
 */
public abstract class FulfillmentException extends RuntimeException {

  protected FulfillmentException(String message) {
    super(message);
  }
}
