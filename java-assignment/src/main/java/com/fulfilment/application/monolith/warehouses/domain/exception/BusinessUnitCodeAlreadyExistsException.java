package com.fulfilment.application.monolith.warehouses.domain.exception;

/** Raised when creating a warehouse with a business unit code already in active use. Maps to 409. */
public class BusinessUnitCodeAlreadyExistsException extends WarehouseException {

  public BusinessUnitCodeAlreadyExistsException(String businessUnitCode) {
    super("A warehouse with business unit code '" + businessUnitCode + "' already exists");
  }
}
