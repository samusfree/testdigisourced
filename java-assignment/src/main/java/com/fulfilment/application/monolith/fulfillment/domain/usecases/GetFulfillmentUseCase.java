package com.fulfilment.application.monolith.fulfillment.domain.usecases;

import com.fulfilment.application.monolith.fulfillment.domain.exception.FulfillmentNotFoundException;
import com.fulfilment.application.monolith.fulfillment.domain.models.Fulfillment;
import com.fulfilment.application.monolith.fulfillment.domain.ports.FulfillmentStore;
import com.fulfilment.application.monolith.fulfillment.domain.ports.GetFulfillmentOperation;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class GetFulfillmentUseCase implements GetFulfillmentOperation {

  private final FulfillmentStore fulfillmentStore;

  public GetFulfillmentUseCase(FulfillmentStore fulfillmentStore) {
    this.fulfillmentStore = fulfillmentStore;
  }

  @Override
  public Fulfillment getById(Long id) {
    Fulfillment fulfillment = fulfillmentStore.getByInternalId(id);
    if (fulfillment == null) {
      throw FulfillmentNotFoundException.byId(id);
    }
    return fulfillment;
  }
}
