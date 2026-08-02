package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import org.jboss.resteasy.reactive.server.ServerResponseFilter;

/**
 * Maps the create-warehouse response to HTTP 201, honoring the OpenAPI contract. The routing
 * metadata lives on the generated {@code WarehouseResource} interface, so a method-level
 * {@code @ResponseStatus} on the implementation is not applied; this filter sets the status for the
 * successful {@code POST /warehouse} instead. The replacement endpoint (a sub-path) keeps 200.
 */
public class WarehouseResponseFilters {

  private static final String WAREHOUSE_PATH = "/warehouse";

  @ServerResponseFilter
  public void setCreatedStatusOnWarehouseCreation(
      ContainerRequestContext request, ContainerResponseContext response) {
    String path = request.getUriInfo().getPath();
    if ("POST".equals(request.getMethod())
        && WAREHOUSE_PATH.equals(path)
        && response.getStatus() == 200) {
      response.setStatus(201);
    }
  }
}
