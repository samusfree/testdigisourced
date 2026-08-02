package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  @Override
  public List<Warehouse> getAll() {
    // Operational view: only active (non-archived) warehouses. Archived rows are kept as history.
    return this.find("archivedAt is null").stream().map(DbWarehouse::toWarehouse).toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    persist(DbWarehouse.fromWarehouse(warehouse));
  }

  @Override
  public void update(Warehouse warehouse) {
    DbWarehouse entity = findActiveEntityByBusinessUnitCode(warehouse.businessUnitCode);
    if (entity == null) {
      // Defensive: the use case is expected to validate existence before calling update.
      throw new IllegalStateException(
          "Cannot update: no active warehouse for business unit code "
              + warehouse.businessUnitCode);
    }
    // Managed entity: field changes are flushed on transaction commit (dirty checking).
    entity.applyFrom(warehouse);
  }

  @Override
  public void remove(Warehouse warehouse) {
    delete("businessUnitCode = ?1 and archivedAt is null", warehouse.businessUnitCode);
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    DbWarehouse entity = findActiveEntityByBusinessUnitCode(buCode);
    return entity == null ? null : entity.toWarehouse();
  }

  @Override
  public Warehouse getByInternalId(Long id) {
    // Panache findById by primary key, returns active or archived (history).
    DbWarehouse entity = findById(id);
    return entity == null ? null : entity.toWarehouse();
  }

  private DbWarehouse findActiveEntityByBusinessUnitCode(String buCode) {
    return find("businessUnitCode = ?1 and archivedAt is null", buCode).firstResult();
  }
}
