package com.fulfilment.application.monolith.warehouses.domain.models;

import java.time.LocalDateTime;

public class Warehouse {

  // unique identifier
  public String businessUnitCode;

  public String location;

  public Integer capacity;

  public Integer stock;

  public WarehouseStatus status;

  public LocalDateTime createdAt;

  public LocalDateTime updatedAt;

  public LocalDateTime archivedAt;
}
