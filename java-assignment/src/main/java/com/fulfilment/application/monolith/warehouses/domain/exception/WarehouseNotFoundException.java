package com.fulfilment.application.monolith.warehouses.domain.exception;

/** Raised when a warehouse cannot be found by its identifier. Maps to HTTP 404. */
public class WarehouseNotFoundException extends WarehouseException {

  private WarehouseNotFoundException(String message) {
    super(message);
  }

  public static WarehouseNotFoundException byBusinessUnitCode(String businessUnitCode) {
    return new WarehouseNotFoundException(
        "Warehouse with business unit code '" + businessUnitCode + "' was not found");
  }

  public static WarehouseNotFoundException byId(Object id) {
    return new WarehouseNotFoundException("Warehouse with id '" + id + "' was not found");
  }
}
