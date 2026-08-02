package com.fulfilment.application.monolith.warehouses.domain.exception;

/** Raised when no active warehouse exists for a given business unit code. Maps to HTTP 404. */
public class WarehouseNotFoundException extends WarehouseException {

  public WarehouseNotFoundException(String businessUnitCode) {
    super("Warehouse with business unit code '" + businessUnitCode + "' was not found");
  }
}
