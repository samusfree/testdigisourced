package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.domain.exception.BusinessUnitCodeAlreadyExistsException;
import com.fulfilment.application.monolith.warehouses.domain.exception.CapacityExceededException;
import com.fulfilment.application.monolith.warehouses.domain.exception.InvalidLocationException;
import com.fulfilment.application.monolith.warehouses.domain.exception.MaxWarehousesReachedException;
import com.fulfilment.application.monolith.warehouses.domain.exception.WarehouseException;
import com.fulfilment.application.monolith.warehouses.domain.exception.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.exception.WarehouseReplacementException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

/**
 * Translates domain {@link WarehouseException}s into HTTP responses. This is the single place where
 * warehouse business errors are mapped to status codes, keeping the domain free of HTTP concerns.
 */
@Provider
public class WarehouseExceptionMapper implements ExceptionMapper<WarehouseException> {

  @Override
  public Response toResponse(WarehouseException exception) {
    int status = statusFor(exception);
    var body =
        Map.of(
            "code", status,
            "error", exception.getMessage());
    return Response.status(status).entity(body).build();
  }

  private int statusFor(WarehouseException exception) {
    if (exception instanceof WarehouseNotFoundException) {
      return 404;
    }
    if (exception instanceof BusinessUnitCodeAlreadyExistsException
        || exception instanceof MaxWarehousesReachedException) {
      return 409;
    }
    if (exception instanceof InvalidLocationException
        || exception instanceof CapacityExceededException
        || exception instanceof WarehouseReplacementException) {
      return 400;
    }
    // Any future WarehouseException defaults to a client error.
    return 400;
  }
}
