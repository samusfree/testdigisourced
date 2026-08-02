package com.fulfilment.application.monolith.warehouses.domain.exception;

/**
 * Raised when a replacement violates a replace-specific rule (different area, stock mismatch, or
 * the new warehouse cannot accommodate the previous stock). Maps to HTTP 400.
 */
public class WarehouseReplacementException extends WarehouseException {

  public WarehouseReplacementException(String message) {
    super(message);
  }
}
