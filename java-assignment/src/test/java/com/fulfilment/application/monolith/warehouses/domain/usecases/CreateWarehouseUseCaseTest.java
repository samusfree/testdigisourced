package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static com.fulfilment.application.monolith.warehouses.domain.usecases.WarehouseTestFixtures.activeWarehouse;
import static com.fulfilment.application.monolith.warehouses.domain.usecases.WarehouseTestFixtures.locationResolver;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.exception.BusinessUnitCodeAlreadyExistsException;
import com.fulfilment.application.monolith.warehouses.domain.exception.CapacityExceededException;
import com.fulfilment.application.monolith.warehouses.domain.exception.InvalidLocationException;
import com.fulfilment.application.monolith.warehouses.domain.exception.MaxWarehousesReachedException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.models.WarehouseStatus;
import org.junit.jupiter.api.Test;

public class CreateWarehouseUseCaseTest {

  @Test
  public void shouldCreateWhenAllValidationsPass() {
    var store = new InMemoryWarehouseStore();
    var useCase = new CreateWarehouseUseCase(store, locationResolver());

    useCase.create(activeWarehouse("MWH.100", "AMSTERDAM-001", 50, 10));

    assertEquals(1, store.getAll().size());
    Warehouse created = store.getAll().get(0);
    assertEquals("MWH.100", created.businessUnitCode);
    assertEquals(WarehouseStatus.ACTIVE, created.status);
  }

  @Test
  public void shouldRejectInvalidLocation() {
    var store = new InMemoryWarehouseStore();
    var useCase = new CreateWarehouseUseCase(store, locationResolver());

    assertThrows(
        InvalidLocationException.class,
        () -> useCase.create(activeWarehouse("MWH.100", "NOWHERE-001", 50, 10)));
  }

  @Test
  public void shouldRejectDuplicateBusinessUnitCode() {
    var store =
        new InMemoryWarehouseStore(activeWarehouse("MWH.100", "AMSTERDAM-001", 50, 10));
    var useCase = new CreateWarehouseUseCase(store, locationResolver());

    assertThrows(
        BusinessUnitCodeAlreadyExistsException.class,
        () -> useCase.create(activeWarehouse("MWH.100", "AMSTERDAM-001", 20, 5)));
  }

  @Test
  public void shouldRejectWhenMaxNumberOfWarehousesReached() {
    // ZWOLLE-001 allows only 1 warehouse.
    var store = new InMemoryWarehouseStore(activeWarehouse("MWH.1", "ZWOLLE-001", 20, 5));
    var useCase = new CreateWarehouseUseCase(store, locationResolver());

    assertThrows(
        MaxWarehousesReachedException.class,
        () -> useCase.create(activeWarehouse("MWH.2", "ZWOLLE-001", 10, 5)));
  }

  @Test
  public void shouldRejectWhenStockExceedsCapacity() {
    var store = new InMemoryWarehouseStore();
    var useCase = new CreateWarehouseUseCase(store, locationResolver());

    assertThrows(
        CapacityExceededException.class,
        () -> useCase.create(activeWarehouse("MWH.100", "AMSTERDAM-001", 10, 20)));
  }

  @Test
  public void shouldRejectWhenLocationMaxCapacityExceeded() {
    // AMSTERDAM-002 max capacity 75; 50 already used, adding 30 -> 80 > 75.
    var store =
        new InMemoryWarehouseStore(activeWarehouse("MWH.1", "AMSTERDAM-002", 50, 10));
    var useCase = new CreateWarehouseUseCase(store, locationResolver());

    assertThrows(
        CapacityExceededException.class,
        () -> useCase.create(activeWarehouse("MWH.2", "AMSTERDAM-002", 30, 5)));
  }
}
