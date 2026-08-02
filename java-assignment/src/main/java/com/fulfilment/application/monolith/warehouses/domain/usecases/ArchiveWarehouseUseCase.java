package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.exception.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.models.WarehouseStatus;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Clock;
import java.time.LocalDateTime;

@ApplicationScoped
public class ArchiveWarehouseUseCase implements ArchiveWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final Clock clock;

  public ArchiveWarehouseUseCase(WarehouseStore warehouseStore) {
    this(warehouseStore, Clock.systemUTC());
  }

  @Inject
  public ArchiveWarehouseUseCase(WarehouseStore warehouseStore, Clock clock) {
    this.warehouseStore = warehouseStore;
    this.clock = clock;
  }

  @Override
  public void archive(Warehouse warehouse) {
    Warehouse existing = warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode);
    if (existing == null) {
      throw WarehouseNotFoundException.byBusinessUnitCode(warehouse.businessUnitCode);
    }

    // Soft delete: keep the row for history/traceability, flip the lifecycle state.
    existing.status = WarehouseStatus.ARCHIVED;
    existing.archivedAt = LocalDateTime.now(clock);
    warehouseStore.update(existing);
  }
}
