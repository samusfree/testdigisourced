package com.fulfilment.application.monolith.fulfillment.domain.rules;

public class FulfillmentContext {

  public final Long storeId;
  public final Long productId;
  public final Long warehouseId;
  public final String businessUnitCode;
  public final boolean isWarehouseActive;
  public final boolean isDuplicate;

  public final long currentDistinctWarehousesForStoreProduct;
  public final long currentDistinctWarehousesForStore;
  public final long currentDistinctProductsForWarehouse;

  public final boolean isWarehouseAlreadyLinkedToStoreProduct;
  public final boolean isWarehouseAlreadyLinkedToStore;
  public final boolean isProductAlreadyLinkedToWarehouse;

  public FulfillmentContext(
      Long storeId,
      Long productId,
      Long warehouseId,
      String businessUnitCode,
      boolean isWarehouseActive,
      boolean isDuplicate,
      long currentDistinctWarehousesForStoreProduct,
      long currentDistinctWarehousesForStore,
      long currentDistinctProductsForWarehouse,
      boolean isWarehouseAlreadyLinkedToStoreProduct,
      boolean isWarehouseAlreadyLinkedToStore,
      boolean isProductAlreadyLinkedToWarehouse) {
    this.storeId = storeId;
    this.productId = productId;
    this.warehouseId = warehouseId;
    this.businessUnitCode = businessUnitCode;
    this.isWarehouseActive = isWarehouseActive;
    this.isDuplicate = isDuplicate;
    this.currentDistinctWarehousesForStoreProduct = currentDistinctWarehousesForStoreProduct;
    this.currentDistinctWarehousesForStore = currentDistinctWarehousesForStore;
    this.currentDistinctProductsForWarehouse = currentDistinctProductsForWarehouse;
    this.isWarehouseAlreadyLinkedToStoreProduct =
        isWarehouseAlreadyLinkedToStoreProduct;
    this.isWarehouseAlreadyLinkedToStore = isWarehouseAlreadyLinkedToStore;
    this.isProductAlreadyLinkedToWarehouse = isProductAlreadyLinkedToWarehouse;
  }
}
