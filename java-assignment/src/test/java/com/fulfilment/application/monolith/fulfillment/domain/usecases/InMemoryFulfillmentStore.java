package com.fulfilment.application.monolith.fulfillment.domain.usecases;

import com.fulfilment.application.monolith.fulfillment.domain.models.Fulfillment;
import com.fulfilment.application.monolith.fulfillment.domain.ports.FulfillmentStore;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class InMemoryFulfillmentStore implements FulfillmentStore {

  public final List<Fulfillment> fulfillments = new ArrayList<>();
  public final HashSet<Long> existingStoreIds = new HashSet<>();
  public final HashSet<Long> existingProductIds = new HashSet<>();
  public final List<WarehouseInfo> warehouses = new ArrayList<>();

  public long nextId = 1L;

  @Override
  public void lockStore(Long storeId) {}

  @Override
  public void lockWarehouse(Long warehouseId) {}

  @Override
  public boolean storeExists(Long storeId) {
    return existingStoreIds.contains(storeId);
  }

  @Override
  public boolean productExists(Long productId) {
    return existingProductIds.contains(productId);
  }

  @Override
  public WarehouseInfo findActiveWarehouseByBusinessUnitCode(String businessUnitCode) {
    return warehouses.stream()
        .filter(w -> w.businessUnitCode.equals(businessUnitCode))
        .findFirst()
        .orElse(null);
  }

  @Override
  public boolean existsAssociation(Long storeId, Long productId, Long warehouseId) {
    return fulfillments.stream()
        .anyMatch(
            f ->
                f.storeId.equals(storeId)
                    && f.productId.equals(productId)
                    && f.warehouseId.equals(warehouseId));
  }

  @Override
  public long countDistinctWarehousesByStoreAndProduct(Long storeId, Long productId) {
    return fulfillments.stream()
        .filter(f -> f.storeId.equals(storeId) && f.productId.equals(productId))
        .map(f -> f.warehouseId)
        .distinct()
        .count();
  }

  @Override
  public long countDistinctWarehousesByStore(Long storeId) {
    return fulfillments.stream()
        .filter(f -> f.storeId.equals(storeId))
        .map(f -> f.warehouseId)
        .distinct()
        .count();
  }

  @Override
  public long countDistinctProductsByWarehouse(Long warehouseId) {
    return fulfillments.stream()
        .filter(f -> f.warehouseId.equals(warehouseId))
        .map(f -> f.productId)
        .distinct()
        .count();
  }

  @Override
  public boolean isWarehouseLinkedToStoreProduct(Long storeId, Long productId, Long warehouseId) {
    return existsAssociation(storeId, productId, warehouseId);
  }

  @Override
  public boolean isWarehouseLinkedToStore(Long storeId, Long warehouseId) {
    return fulfillments.stream()
        .anyMatch(f -> f.storeId.equals(storeId) && f.warehouseId.equals(warehouseId));
  }

  @Override
  public boolean isProductLinkedToWarehouse(Long productId, Long warehouseId) {
    return fulfillments.stream()
        .anyMatch(f -> f.productId.equals(productId) && f.warehouseId.equals(warehouseId));
  }

  @Override
  public Fulfillment create(
      Long storeId, Long productId, Long warehouseId, String businessUnitCode) {
    Fulfillment fulfillment =
        new Fulfillment(
            nextId++, storeId, productId, warehouseId, businessUnitCode, LocalDateTime.now());
    fulfillments.add(fulfillment);
    return fulfillment;
  }

  @Override
  public List<Fulfillment> findByFilter(Long storeId, String businessUnitCode) {
    return fulfillments.stream()
        .filter(
            f ->
                (storeId == null || f.storeId.equals(storeId))
                    && (businessUnitCode == null || f.businessUnitCode.equals(businessUnitCode)))
        .toList();
  }

  @Override
  public Fulfillment getByInternalId(Long id) {
    return fulfillments.stream().filter(f -> f.id.equals(id)).findFirst().orElse(null);
  }

  @Override
  public boolean remove(Long id) {
    return fulfillments.removeIf(f -> f.id.equals(id));
  }
}
