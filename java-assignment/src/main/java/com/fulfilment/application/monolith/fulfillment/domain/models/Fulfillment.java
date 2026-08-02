package com.fulfilment.application.monolith.fulfillment.domain.models;

import java.time.LocalDateTime;

public class Fulfillment {

  public Long id;
  public Long storeId;
  public Long productId;
  public Long warehouseId;
  public String businessUnitCode;
  public LocalDateTime createdAt;

  public Fulfillment() {}

  public Fulfillment(
      Long id,
      Long storeId,
      Long productId,
      Long warehouseId,
      String businessUnitCode,
      LocalDateTime createdAt) {
    this.id = id;
    this.storeId = storeId;
    this.productId = productId;
    this.warehouseId = warehouseId;
    this.businessUnitCode = businessUnitCode;
    this.createdAt = createdAt;
  }
}
