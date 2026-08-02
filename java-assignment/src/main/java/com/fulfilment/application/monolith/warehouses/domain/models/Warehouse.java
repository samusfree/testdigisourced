package com.fulfilment.application.monolith.warehouses.domain.models;

import java.time.LocalDateTime;

public class Warehouse {

  // internal database identifier (server-generated)
  public Long id;

  // business unit code identifying the warehouse lineage
  public String businessUnitCode;

  public String location;

  public Integer capacity;

  public Integer stock;

  public WarehouseStatus status;

  public LocalDateTime createdAt;

  public LocalDateTime updatedAt;

  public LocalDateTime archivedAt;
}
