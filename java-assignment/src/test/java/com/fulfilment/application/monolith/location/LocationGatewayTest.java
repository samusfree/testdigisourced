package com.fulfilment.application.monolith.location;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class LocationGatewayTest {

  private final LocationGateway locationGateway = new LocationGateway(stubConfig());

  @Test
  public void testWhenResolveExistingLocationShouldReturn() {
    // when
    Location location = locationGateway.resolveByIdentifier("ZWOLLE-001");

    // then
    assertEquals("ZWOLLE-001", location.identification);
    assertEquals(1, location.maxNumberOfWarehouses);
    assertEquals(40, location.maxCapacity);
  }

  @Test
  public void testWhenResolveNonExistingLocationShouldReturnNull() {
    // when
    Location location = locationGateway.resolveByIdentifier("NON-EXISTING-001");

    // then
    assertNull(location);
  }

  private static LocationConfig stubConfig() {
    return () ->
        Map.of(
            "ZWOLLE-001", locationProperties(1, 40),
            "AMSTERDAM-001", locationProperties(5, 100));
  }

  private static LocationConfig.LocationProperties locationProperties(
      int maxNumberOfWarehouses, int maxCapacity) {
    return new LocationConfig.LocationProperties() {
      @Override
      public int maxNumberOfWarehouses() {
        return maxNumberOfWarehouses;
      }

      @Override
      public int maxCapacity() {
        return maxCapacity;
      }
    };
  }
}
