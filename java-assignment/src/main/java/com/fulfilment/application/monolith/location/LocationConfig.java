package com.fulfilment.application.monolith.location;

import io.smallrye.config.ConfigMapping;
import java.util.Map;

/**
 * Type-safe configuration for the available {@code Location} reference data. Replaces the previously
 * hard-coded static list so locations can be maintained per environment without code changes.
 *
 * <p>Configured under the {@code location.definitions} prefix, keyed by the location identification,
 * e.g.:
 *
 * <pre>
 * location.definitions."ZWOLLE-001".max-number-of-warehouses=1
 * location.definitions."ZWOLLE-001".max-capacity=40
 * </pre>
 */
@ConfigMapping(prefix = "location")
public interface LocationConfig {

  /** Location definitions keyed by their identification (e.g. {@code ZWOLLE-001}). */
  Map<String, LocationProperties> definitions();

  interface LocationProperties {

    /** Maximum number of warehouses that can be created in this location. */
    int maxNumberOfWarehouses();

    /** Maximum capacity of the location, summing all warehouse capacities. */
    int maxCapacity();
  }
}
