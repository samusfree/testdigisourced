package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.exception.BusinessUnitCodeAlreadyExistsException;
import com.fulfilment.application.monolith.warehouses.domain.exception.CapacityExceededException;
import com.fulfilment.application.monolith.warehouses.domain.exception.InvalidLocationException;
import com.fulfilment.application.monolith.warehouses.domain.exception.MaxWarehousesReachedException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.models.WarehouseStatus;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public CreateWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void create(Warehouse warehouse) {
    // 1. Location must be a valid, existing location.
    Location location = locationResolver.resolveByIdentifier(warehouse.location);
    if (location == null) {
      throw new InvalidLocationException(warehouse.location);
    }

    // 2. The business unit code must not already be in active use.
    if (warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode) != null) {
      throw new BusinessUnitCodeAlreadyExistsException(warehouse.businessUnitCode);
    }

    var activeAtLocation =
        warehouseStore.getAll().stream()
            .filter(w -> location.identification.equals(w.location))
            .toList();

    // 3. The location must not have reached its maximum number of warehouses.
    if (activeAtLocation.size() >= location.maxNumberOfWarehouses) {
      throw new MaxWarehousesReachedException(
          location.identification, location.maxNumberOfWarehouses);
    }

    // 4. The warehouse must be able to hold its own stock.
    if (warehouse.stock > warehouse.capacity) {
      throw new CapacityExceededException(
          "Warehouse stock ("
              + warehouse.stock
              + ") exceeds its capacity ("
              + warehouse.capacity
              + ")");
    }

    // 5. The sum of active capacities at the location must not exceed the location maximum.
    int usedCapacity = activeAtLocation.stream().mapToInt(w -> w.capacity).sum();
    if (usedCapacity + warehouse.capacity > location.maxCapacity) {
      throw new CapacityExceededException(
          "Adding capacity "
              + warehouse.capacity
              + " would exceed the maximum capacity ("
              + location.maxCapacity
              + ") of location '"
              + location.identification
              + "'");
    }

    // All validations passed: create the warehouse.
    warehouse.status = WarehouseStatus.ACTIVE;
    warehouseStore.create(warehouse);
  }
}
