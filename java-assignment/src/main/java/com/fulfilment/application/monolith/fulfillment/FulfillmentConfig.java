package com.fulfilment.application.monolith.fulfillment;

import io.smallrye.config.ConfigMapping;

@ConfigMapping(prefix = "fulfillment")
public interface FulfillmentConfig {

  /** Maximum number of different warehouses that can fulfill a single product for a given store. */
  int maxWarehousesPerStoreProduct();

  /** Maximum number of different warehouses that can fulfill a single store. */
  int maxWarehousesPerStore();

  /** Maximum number of product types a single warehouse can store/fulfill. */
  int maxProductsPerWarehouse();
}
