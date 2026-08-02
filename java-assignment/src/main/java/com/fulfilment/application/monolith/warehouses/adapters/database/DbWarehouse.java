package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.models.WarehouseStatus;
import jakarta.persistence.Cacheable;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "warehouse",
    // Non-unique indexes: businessUnitCode is NOT globally unique because a "replace" archives
    // the old warehouse and creates a new one reusing the same code (history is kept). Active
    // uniqueness is enforced as a business rule in the use case. A partial unique index
    // (WHERE archived_at IS NULL) would enforce it at the DB level but is DB-specific.
    indexes = {
      @Index(name = "idx_warehouse_business_unit_code", columnList = "businessUnitCode"),
      @Index(name = "idx_warehouse_status", columnList = "status"),
      @Index(name = "idx_warehouse_location", columnList = "location")
    })
@Cacheable
public class DbWarehouse {

  @Id @GeneratedValue public Long id;

  public String businessUnitCode;

  public String location;

  public Integer capacity;

  public Integer stock;

  @Enumerated(EnumType.STRING)
  public WarehouseStatus status;

  public LocalDateTime createdAt;

  public LocalDateTime updatedAt;

  public LocalDateTime archivedAt;

  public DbWarehouse() {}

  /** Audit stamps: set creation time once and refresh the update time on insert. */
  @PrePersist
  void onPrePersist() {
    LocalDateTime now = LocalDateTime.now();
    if (this.createdAt == null) {
      this.createdAt = now;
    }
    this.updatedAt = now;
  }

  /** Audit stamp: refresh the update time on every modification (including archive). */
  @PreUpdate
  void onPreUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  /** Builds a new persistence entity from a domain warehouse. */
  public static DbWarehouse fromWarehouse(Warehouse warehouse) {
    var entity = new DbWarehouse();
    entity.applyFrom(warehouse);
    return entity;
  }

  /**
   * Copies the business fields from a domain warehouse onto this entity. Audit timestamps
   * ({@code createdAt}/{@code updatedAt}) are managed automatically by the JPA lifecycle callbacks
   * and are intentionally not copied here, so an update can never clobber the creation time.
   */
  public void applyFrom(Warehouse warehouse) {
    this.businessUnitCode = warehouse.businessUnitCode;
    this.location = warehouse.location;
    this.capacity = warehouse.capacity;
    this.stock = warehouse.stock;
    this.status = warehouse.status;
    this.archivedAt = warehouse.archivedAt;
  }

  public Warehouse toWarehouse() {
    var warehouse = new Warehouse();
    warehouse.id = this.id;
    warehouse.businessUnitCode = this.businessUnitCode;
    warehouse.location = this.location;
    warehouse.capacity = this.capacity;
    warehouse.stock = this.stock;
    warehouse.status = this.status;
    warehouse.createdAt = this.createdAt;
    warehouse.updatedAt = this.updatedAt;
    warehouse.archivedAt = this.archivedAt;
    return warehouse;
  }
}
