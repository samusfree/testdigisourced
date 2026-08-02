package com.fulfilment.application.monolith.warehouses.domain.exception;

/**
 * Raised when a warehouse's capacity cannot handle its stock, or when the location's aggregate
 * maximum capacity would be exceeded. Maps to HTTP 400.
 */
public class CapacityExceededException extends WarehouseException {

  public CapacityExceededException(String message) {
    super(message);
  }
}
