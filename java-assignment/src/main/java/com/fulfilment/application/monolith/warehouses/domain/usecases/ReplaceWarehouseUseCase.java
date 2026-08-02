package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.exception.CapacityExceededException;
import com.fulfilment.application.monolith.warehouses.domain.exception.InvalidLocationException;
import com.fulfilment.application.monolith.warehouses.domain.exception.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.exception.WarehouseReplacementException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.models.WarehouseStatus;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Clock;
import java.time.LocalDateTime;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;
  private final Clock clock;

  public ReplaceWarehouseUseCase(
      WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this(warehouseStore, locationResolver, Clock.systemUTC());
  }

  @Inject
  public ReplaceWarehouseUseCase(
      WarehouseStore warehouseStore, LocationResolver locationResolver, Clock clock) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
    this.clock = clock;
  }

  @Override
  public void replace(Warehouse newWarehouse) {
    // 1. There must be an active warehouse with this business unit code to replace.
    Warehouse existing = warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (existing == null) {
      throw WarehouseNotFoundException.byBusinessUnitCode(newWarehouse.businessUnitCode);
    }

    // 2. The new warehouse's location must be valid.
    Location location = locationResolver.resolveByIdentifier(newWarehouse.location);
    if (location == null) {
      throw new InvalidLocationException(newWarehouse.location);
    }

    // 3. A replacement happens in the SAME area (assumption: "same area" == same location, per
    //    BRIEFING.md). Relocating via replace is not allowed.
    if (!existing.location.equals(newWarehouse.location)) {
      throw new WarehouseReplacementException(
          "A replacement must be in the same location as the warehouse being replaced ('"
              + existing.location
              + "'), but was '"
              + newWarehouse.location
              + "'");
    }

    // 4. Stock matching: the new warehouse must carry exactly the previous stock.
    if (!newWarehouse.stock.equals(existing.stock)) {
      throw new WarehouseReplacementException(
          "The new warehouse stock ("
              + newWarehouse.stock
              + ") must match the stock of the warehouse being replaced ("
              + existing.stock
              + ")");
    }

    // 5. Accommodation: the new capacity must be able to hold the previous stock.
    if (newWarehouse.capacity < existing.stock) {
      throw new WarehouseReplacementException(
          "The new warehouse capacity ("
              + newWarehouse.capacity
              + ") cannot accommodate the stock of the warehouse being replaced ("
              + existing.stock
              + ")");
    }

    // 6. Base rule: the new warehouse must be able to hold its own stock.
    if (newWarehouse.stock > newWarehouse.capacity) {
      throw new CapacityExceededException(
          "Warehouse stock ("
              + newWarehouse.stock
              + ") exceeds its capacity ("
              + newWarehouse.capacity
              + ")");
    }

    // 7. Location capacity: since the old warehouse is being archived, its capacity frees up.
    //    Assumption (documented, see QUESTIONS.md): base "max capacity per location" still applies
    //    to replace; the max-count rule is skipped because a one-for-one swap keeps the count.
    int usedCapacityExcludingReplaced =
        warehouseStore.getAll().stream()
                .filter(w -> location.identification.equals(w.location))
                .mapToInt(w -> w.capacity)
                .sum()
            - existing.capacity;
    if (usedCapacityExcludingReplaced + newWarehouse.capacity > location.maxCapacity) {
      throw new CapacityExceededException(
          "Replacing with capacity "
              + newWarehouse.capacity
              + " would exceed the maximum capacity ("
              + location.maxCapacity
              + ") of location '"
              + location.identification
              + "'");
    }

    // Atomic (transaction owned by the driving adapter): archive the old, create the new.
    existing.status = WarehouseStatus.ARCHIVED;
    existing.archivedAt = LocalDateTime.now(clock);
    warehouseStore.update(existing);

    newWarehouse.status = WarehouseStatus.ACTIVE;
    warehouseStore.create(newWarehouse);
  }
}
