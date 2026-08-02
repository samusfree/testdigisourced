package com.fulfilment.application.monolith.warehouses.domain.exception;

/**
 * Base type for all warehouse domain errors. Lives in the domain layer and carries no HTTP/JAX-RS
 * concerns; the REST adapter is responsible for mapping each subtype to a status code.
 */
public abstract class WarehouseException extends RuntimeException {

  protected WarehouseException(String message) {
    super(message);
  }
}
