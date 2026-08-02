package com.fulfilment.application.monolith.fulfillment.adapters.database;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import jakarta.persistence.Cacheable;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "fulfillment_association",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uk_fulfillment_store_product_warehouse",
          columnNames = {"store_id", "product_id", "warehouse_id"})
    },
    indexes = {
      @Index(name = "idx_fulfillment_store_id", columnList = "store_id"),
      @Index(name = "idx_fulfillment_product_id", columnList = "product_id"),
      @Index(name = "idx_fulfillment_warehouse_id", columnList = "warehouse_id")
    })
@Cacheable
public class DbFulfillmentAssociation {

  @Id @GeneratedValue public Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "store_id", nullable = false)
  public Store store;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "product_id", nullable = false)
  public Product product;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "warehouse_id", nullable = false)
  public DbWarehouse warehouse;

  public LocalDateTime createdAt;

  public DbFulfillmentAssociation() {}

  @PrePersist
  void onPrePersist() {
    if (this.createdAt == null) {
      this.createdAt = LocalDateTime.now();
    }
  }
}
