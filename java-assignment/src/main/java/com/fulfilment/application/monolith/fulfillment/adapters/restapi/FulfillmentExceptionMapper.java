package com.fulfilment.application.monolith.fulfillment.adapters.restapi;

import com.fulfilment.application.monolith.fulfillment.domain.exception.ActiveWarehouseRequiredException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.FulfillmentAssociationAlreadyExistsException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.FulfillmentException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.FulfillmentNotFoundException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.InvalidFulfillmentRequestException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.MaxProductsPerWarehouseException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.MaxWarehousesPerStoreException;
import com.fulfilment.application.monolith.fulfillment.domain.exception.MaxWarehousesPerStoreProductException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

/**
 * Translates domain {@link FulfillmentException}s into HTTP responses. This is the single place where
 * fulfillment business errors are mapped to status codes, keeping the domain free of HTTP concerns.
 */
@Provider
public class FulfillmentExceptionMapper implements ExceptionMapper<FulfillmentException> {

  @Override
  public Response toResponse(FulfillmentException exception) {
    int status = statusFor(exception);
    var body =
        Map.of(
            "code", status,
            "error", exception.getMessage());
    return Response.status(status).entity(body).build();
  }

  private int statusFor(FulfillmentException exception) {
    if (exception instanceof FulfillmentNotFoundException) {
      return 404;
    }
    if (exception instanceof FulfillmentAssociationAlreadyExistsException
        || exception instanceof MaxWarehousesPerStoreProductException
        || exception instanceof MaxWarehousesPerStoreException
        || exception instanceof MaxProductsPerWarehouseException) {
      return 409;
    }
    if (exception instanceof ActiveWarehouseRequiredException
        || exception instanceof InvalidFulfillmentRequestException) {
      return 400;
    }
    return 400;
  }
}
