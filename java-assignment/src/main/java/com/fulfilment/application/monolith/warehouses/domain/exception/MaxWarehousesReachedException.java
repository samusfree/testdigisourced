package com.fulfilment.application.monolith.warehouses.domain.exception;

/** Raised when a location already holds its maximum number of warehouses. Maps to HTTP 409. */
public class MaxWarehousesReachedException extends WarehouseException {

  public MaxWarehousesReachedException(String location, int maxNumberOfWarehouses) {
    super(
        "Location '"
            + location
            + "' has reached its maximum number of warehouses ("
            + maxNumberOfWarehouses
            + ")");
  }
}
