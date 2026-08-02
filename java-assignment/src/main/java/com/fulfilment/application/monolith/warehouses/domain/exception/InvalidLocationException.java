package com.fulfilment.application.monolith.warehouses.domain.exception;

/** Raised when a warehouse references a location that does not exist. Maps to HTTP 400. */
public class InvalidLocationException extends WarehouseException {

  public InvalidLocationException(String location) {
    super("Location '" + location + "' is not a valid, existing location");
  }
}
