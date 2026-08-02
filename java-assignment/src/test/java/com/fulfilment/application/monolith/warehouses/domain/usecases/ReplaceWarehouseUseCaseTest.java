package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static com.fulfilment.application.monolith.warehouses.domain.usecases.WarehouseTestFixtures.activeWarehouse;
import static com.fulfilment.application.monolith.warehouses.domain.usecases.WarehouseTestFixtures.locationResolver;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.exception.CapacityExceededException;
import com.fulfilment.application.monolith.warehouses.domain.exception.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.exception.WarehouseReplacementException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import org.junit.jupiter.api.Test;

public class ReplaceWarehouseUseCaseTest {

  @Test
  public void shouldReplaceArchivingOldAndCreatingNew() {
    var store = new InMemoryWarehouseStore(activeWarehouse("MWH.1", "AMSTERDAM-001", 50, 10));
    var useCase = new ReplaceWarehouseUseCase(store, locationResolver());

    useCase.replace(activeWarehouse("MWH.1", "AMSTERDAM-001", 60, 10));

    assertEquals(1, store.getAll().size());
    Warehouse active = store.getAll().get(0);
    assertEquals(60, active.capacity);
    // Old row kept as history + new active row.
    assertEquals(2, store.totalCount());
  }

  @Test
  public void shouldRejectReplacingUnknownWarehouse() {
    var store = new InMemoryWarehouseStore();
    var useCase = new ReplaceWarehouseUseCase(store, locationResolver());

    assertThrows(
        WarehouseNotFoundException.class,
        () -> useCase.replace(activeWarehouse("MWH.404", "AMSTERDAM-001", 50, 10)));
  }

  @Test
  public void shouldRejectReplacingIntoDifferentLocation() {
    var store = new InMemoryWarehouseStore(activeWarehouse("MWH.1", "AMSTERDAM-001", 50, 10));
    var useCase = new ReplaceWarehouseUseCase(store, locationResolver());

    assertThrows(
        WarehouseReplacementException.class,
        () -> useCase.replace(activeWarehouse("MWH.1", "AMSTERDAM-002", 50, 10)));
  }

  @Test
  public void shouldRejectWhenStockDoesNotMatch() {
    var store = new InMemoryWarehouseStore(activeWarehouse("MWH.1", "AMSTERDAM-001", 50, 10));
    var useCase = new ReplaceWarehouseUseCase(store, locationResolver());

    assertThrows(
        WarehouseReplacementException.class,
        () -> useCase.replace(activeWarehouse("MWH.1", "AMSTERDAM-001", 50, 15)));
  }

  @Test
  public void shouldRejectWhenNewCapacityCannotAccommodatePreviousStock() {
    var store = new InMemoryWarehouseStore(activeWarehouse("MWH.1", "AMSTERDAM-001", 50, 10));
    var useCase = new ReplaceWarehouseUseCase(store, locationResolver());

    // stock matches (10) but capacity 8 < previous stock 10.
    assertThrows(
        WarehouseReplacementException.class,
        () -> useCase.replace(activeWarehouse("MWH.1", "AMSTERDAM-001", 8, 10)));
  }

  @Test
  public void shouldRejectWhenReplacementExceedsLocationCapacity() {
    // AMSTERDAM-002 max capacity 75; other active warehouse uses 20, replaced one uses 50.
    var store =
        new InMemoryWarehouseStore(
            activeWarehouse("MWH.1", "AMSTERDAM-002", 50, 10),
            activeWarehouse("MWH.2", "AMSTERDAM-002", 20, 5));
    var useCase = new ReplaceWarehouseUseCase(store, locationResolver());

    // Replacing MWH.1 (50) with 60: (70 - 50) + 60 = 80 > 75.
    assertThrows(
        CapacityExceededException.class,
        () -> useCase.replace(activeWarehouse("MWH.1", "AMSTERDAM-002", 60, 10)));
  }
}
