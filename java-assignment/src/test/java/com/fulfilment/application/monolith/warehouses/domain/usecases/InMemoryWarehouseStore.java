package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple in-memory {@link WarehouseStore} test double that mirrors the real repository semantics:
 * queries return only active (non-archived) warehouses, and lookups/updates return copies so the
 * use case under test cannot mutate stored state except through {@code update}/{@code create}.
 */
public class InMemoryWarehouseStore implements WarehouseStore {

  private final List<Warehouse> warehouses = new ArrayList<>();

  public InMemoryWarehouseStore(Warehouse... seed) {
    for (Warehouse w : seed) {
      warehouses.add(copy(w));
    }
  }

  @Override
  public List<Warehouse> getAll() {
    return warehouses.stream().filter(w -> w.archivedAt == null).map(InMemoryWarehouseStore::copy)
        .toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    warehouses.add(copy(warehouse));
  }

  @Override
  public void update(Warehouse warehouse) {
    Warehouse stored = findActive(warehouse.businessUnitCode);
    if (stored == null) {
      throw new IllegalStateException(
          "Cannot update: no active warehouse for " + warehouse.businessUnitCode);
    }
    stored.location = warehouse.location;
    stored.capacity = warehouse.capacity;
    stored.stock = warehouse.stock;
    stored.status = warehouse.status;
    stored.archivedAt = warehouse.archivedAt;
  }

  @Override
  public void remove(Warehouse warehouse) {
    warehouses.removeIf(
        w -> w.archivedAt == null && w.businessUnitCode.equals(warehouse.businessUnitCode));
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    Warehouse stored = findActive(buCode);
    return stored == null ? null : copy(stored);
  }

  @Override
  public Warehouse getByInternalId(Long id) {
    return warehouses.stream()
        .filter(w -> id != null && id.equals(w.id))
        .findFirst()
        .map(InMemoryWarehouseStore::copy)
        .orElse(null);
  }

  /** Total number of rows kept, including archived history (test helper). */
  public long totalCount() {
    return warehouses.size();
  }

  private Warehouse findActive(String buCode) {
    return warehouses.stream()
        .filter(w -> w.archivedAt == null && buCode.equals(w.businessUnitCode))
        .findFirst()
        .orElse(null);
  }

  private static Warehouse copy(Warehouse source) {
    var w = new Warehouse();
    w.id = source.id;
    w.businessUnitCode = source.businessUnitCode;
    w.location = source.location;
    w.capacity = source.capacity;
    w.stock = source.stock;
    w.status = source.status;
    w.createdAt = source.createdAt;
    w.updatedAt = source.updatedAt;
    w.archivedAt = source.archivedAt;
    return w;
  }
}
