package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static com.fulfilment.application.monolith.warehouses.domain.usecases.WarehouseTestFixtures.activeWarehouse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.exception.WarehouseNotFoundException;
import org.junit.jupiter.api.Test;

public class ArchiveWarehouseUseCaseTest {

  @Test
  public void shouldArchiveExistingWarehouse() {
    var store = new InMemoryWarehouseStore(activeWarehouse("MWH.1", "AMSTERDAM-001", 50, 10));
    var useCase = new ArchiveWarehouseUseCase(store);

    useCase.archive(activeWarehouse("MWH.1", "AMSTERDAM-001", 50, 10));

    // No longer in the active view, but kept as history.
    assertEquals(0, store.getAll().size());
    assertEquals(1, store.totalCount());
  }

  @Test
  public void shouldRejectArchivingUnknownWarehouse() {
    var store = new InMemoryWarehouseStore();
    var useCase = new ArchiveWarehouseUseCase(store);

    assertThrows(
        WarehouseNotFoundException.class,
        () -> useCase.archive(activeWarehouse("MWH.404", "AMSTERDAM-001", 50, 10)));
  }
}
