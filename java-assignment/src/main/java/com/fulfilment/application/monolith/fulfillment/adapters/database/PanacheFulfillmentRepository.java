package com.fulfilment.application.monolith.fulfillment.adapters.database;

import com.fulfilment.application.monolith.fulfillment.domain.models.Fulfillment;
import com.fulfilment.application.monolith.fulfillment.domain.ports.FulfillmentStore;
import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.products.ProductRepository;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.models.WarehouseStatus;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class PanacheFulfillmentRepository
    implements PanacheRepository<DbFulfillmentAssociation>, FulfillmentStore {

  private final EntityManager entityManager;
  private final ProductRepository productRepository;
  private final WarehouseRepository warehouseRepository;

  public PanacheFulfillmentRepository(
      EntityManager entityManager,
      ProductRepository productRepository,
      WarehouseRepository warehouseRepository) {
    this.entityManager = entityManager;
    this.productRepository = productRepository;
    this.warehouseRepository = warehouseRepository;
  }

  @Override
  public void lockStore(Long storeId) {
    if (storeId != null) {
      entityManager.find(Store.class, storeId, LockModeType.PESSIMISTIC_WRITE);
    }
  }

  @Override
  public void lockWarehouse(Long warehouseId) {
    if (warehouseId != null) {
      entityManager.find(DbWarehouse.class, warehouseId, LockModeType.PESSIMISTIC_WRITE);
    }
  }

  @Override
  public boolean storeExists(Long storeId) {
    return Store.count("id", storeId) > 0;
  }

  @Override
  public boolean productExists(Long productId) {
    return productRepository.count("id = ?1", productId) > 0;
  }

  @Override
  public WarehouseInfo findActiveWarehouseByBusinessUnitCode(String businessUnitCode) {
    DbWarehouse warehouse =
        warehouseRepository
            .find("businessUnitCode = ?1 and archivedAt is null", businessUnitCode)
            .firstResult();
    if (warehouse == null) {
      return null;
    }
    boolean isActive = warehouse.status == WarehouseStatus.ACTIVE;
    return new WarehouseInfo(warehouse.id, warehouse.businessUnitCode, isActive);
  }

  @Override
  public boolean existsAssociation(Long storeId, Long productId, Long warehouseId) {
    return count(
            "store.id = ?1 and product.id = ?2 and warehouse.id = ?3",
            storeId,
            productId,
            warehouseId)
        > 0;
  }

  @Override
  public long countDistinctWarehousesByStoreAndProduct(Long storeId, Long productId) {
    return find(
            "select count(distinct f.warehouse.id) from DbFulfillmentAssociation f where f.store.id"
                + " = ?1 and f.product.id = ?2",
            storeId,
            productId)
        .project(Long.class)
        .firstResult();
  }

  @Override
  public long countDistinctWarehousesByStore(Long storeId) {
    return find(
            "select count(distinct f.warehouse.id) from DbFulfillmentAssociation f where f.store.id"
                + " = ?1",
            storeId)
        .project(Long.class)
        .firstResult();
  }

  @Override
  public long countDistinctProductsByWarehouse(Long warehouseId) {
    return find(
            "select count(distinct f.product.id) from DbFulfillmentAssociation f where"
                + " f.warehouse.id = ?1",
            warehouseId)
        .project(Long.class)
        .firstResult();
  }

  @Override
  public boolean isWarehouseLinkedToStoreProduct(
      Long storeId, Long productId, Long warehouseId) {
    return count(
            "store.id = ?1 and product.id = ?2 and warehouse.id = ?3",
            storeId,
            productId,
            warehouseId)
        > 0;
  }

  @Override
  public boolean isWarehouseLinkedToStore(Long storeId, Long warehouseId) {
    return count("store.id = ?1 and warehouse.id = ?2", storeId, warehouseId) > 0;
  }

  @Override
  public boolean isProductLinkedToWarehouse(Long productId, Long warehouseId) {
    return count("product.id = ?1 and warehouse.id = ?2", productId, warehouseId) > 0;
  }

  @Override
  public Fulfillment create(
      Long storeId, Long productId, Long warehouseId, String businessUnitCode) {
    DbFulfillmentAssociation entity = new DbFulfillmentAssociation();
    entity.store = entityManager.getReference(Store.class, storeId);
    entity.product = entityManager.getReference(Product.class, productId);
    entity.warehouse = entityManager.getReference(DbWarehouse.class, warehouseId);

    persist(entity);

    return toDomain(entity, businessUnitCode);
  }

  @Override
  public List<Fulfillment> findByFilter(Long storeId, String businessUnitCode) {
    StringBuilder hql = new StringBuilder("from DbFulfillmentAssociation f where 1=1");
    Map<String, Object> params = new HashMap<>();

    if (storeId != null) {
      hql.append(" and f.store.id = :storeId");
      params.put("storeId", storeId);
    }
    if (businessUnitCode != null && !businessUnitCode.isBlank()) {
      hql.append(" and f.warehouse.businessUnitCode = :businessUnitCode");
      params.put("businessUnitCode", businessUnitCode);
    }

    return find(hql.toString(), params).stream()
        .map(entity -> toDomain(entity, entity.warehouse.businessUnitCode))
        .collect(Collectors.toList());
  }

  @Override
  public Fulfillment getByInternalId(Long id) {
    DbFulfillmentAssociation entity = findByIdOptional(id).orElse(null);
    if (entity == null) {
      return null;
    }
    return toDomain(entity, entity.warehouse.businessUnitCode);
  }

  @Override
  public boolean remove(Long id) {
    return delete("id", id) > 0;
  }

  private Fulfillment toDomain(DbFulfillmentAssociation entity, String businessUnitCode) {
    return new Fulfillment(
        entity.id,
        entity.store.id,
        entity.product.id,
        entity.warehouse.id,
        businessUnitCode,
        entity.createdAt);
  }
}
