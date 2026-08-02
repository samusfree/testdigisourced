package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.models.WarehouseStatus;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import java.util.Map;

/** Shared helpers for the warehouse use-case unit tests. */
final class WarehouseTestFixtures {

  private WarehouseTestFixtures() {}

  /** Resolver backed by a small fixed set of locations (identifier -> [maxWarehouses, maxCap]). */
  static LocationResolver locationResolver() {
    Map<String, int[]> locations =
        Map.of(
            "ZWOLLE-001", new int[] {1, 40},
            "AMSTERDAM-001", new int[] {5, 100},
            "AMSTERDAM-002", new int[] {3, 75});
    return identifier -> {
      int[] props = locations.get(identifier);
      return props == null ? null : new Location(identifier, props[0], props[1]);
    };
  }

  static Warehouse activeWarehouse(
      String businessUnitCode, String location, int capacity, int stock) {
    var w = new Warehouse();
    w.businessUnitCode = businessUnitCode;
    w.location = location;
    w.capacity = capacity;
    w.stock = stock;
    w.status = WarehouseStatus.ACTIVE;
    return w;
  }
}
