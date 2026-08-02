package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import org.jboss.resteasy.reactive.server.ServerResponseFilter;

/**
 * Maps creation POST responses for OpenAPI generated interfaces (/warehouse and /fulfillment)
 * to HTTP 201 Created, honoring the OpenAPI contract.
 */
public class WarehouseResponseFilters {

  @ServerResponseFilter
  public void setCreatedStatusOnResourceCreation(
      ContainerRequestContext request, ContainerResponseContext response) {
    String path = request.getUriInfo().getPath();
    if ("POST".equals(request.getMethod())
        && ("/warehouse".equals(path) || "/fulfillment".equals(path))
        && response.getStatus() == 200) {
      response.setStatus(201);
    }
  }
}
