package com.fulfilment.application.monolith.fulfillment.domain.ports;

import com.fulfilment.application.monolith.fulfillment.domain.models.Fulfillment;
import java.util.List;

public interface FulfillmentStore {

  class WarehouseInfo {
    public final Long id;
    public final String businessUnitCode;
    public final boolean active;

    public WarehouseInfo(Long id, String businessUnitCode, boolean active) {
      this.id = id;
      this.businessUnitCode = businessUnitCode;
      this.active = active;
    }
  }

  void lockStore(Long storeId);

  void lockWarehouse(Long warehouseId);

  boolean storeExists(Long storeId);

  boolean productExists(Long productId);

  WarehouseInfo findActiveWarehouseByBusinessUnitCode(String businessUnitCode);

  boolean existsAssociation(Long storeId, Long productId, Long warehouseId);

  long countDistinctWarehousesByStoreAndProduct(Long storeId, Long productId);

  long countDistinctWarehousesByStore(Long storeId);

  long countDistinctProductsByWarehouse(Long warehouseId);

  boolean isWarehouseLinkedToStoreProduct(Long storeId, Long productId, Long warehouseId);

  boolean isWarehouseLinkedToStore(Long storeId, Long warehouseId);

  boolean isProductLinkedToWarehouse(Long productId, Long warehouseId);

  Fulfillment create(Long storeId, Long productId, Long warehouseId, String businessUnitCode);

  List<Fulfillment> findByFilter(Long storeId, String businessUnitCode);

  Fulfillment getByInternalId(Long id);

  boolean remove(Long id);
}
