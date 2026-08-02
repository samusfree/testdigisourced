package com.fulfilment.application.monolith.location;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.HashMap;
import java.util.Map;

@ApplicationScoped
public class LocationGateway implements LocationResolver {

  private final Map<String, Location> locations;

  public LocationGateway(LocationConfig config) {
    this.locations = new HashMap<>();
    config
        .definitions()
        .forEach(
            (identification, props) ->
                this.locations.put(
                    identification,
                    new Location(
                        identification, props.maxNumberOfWarehouses(), props.maxCapacity())));
  }

  @Override
  public Location resolveByIdentifier(String identifier) {
    return locations.get(identifier);
  }
}
