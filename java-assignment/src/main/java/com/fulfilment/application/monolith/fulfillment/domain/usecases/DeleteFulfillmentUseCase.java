package com.fulfilment.application.monolith.fulfillment.domain.usecases;

import com.fulfilment.application.monolith.fulfillment.domain.exception.FulfillmentNotFoundException;
import com.fulfilment.application.monolith.fulfillment.domain.ports.DeleteFulfillmentOperation;
import com.fulfilment.application.monolith.fulfillment.domain.ports.FulfillmentStore;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class DeleteFulfillmentUseCase implements DeleteFulfillmentOperation {

  private final FulfillmentStore fulfillmentStore;

  public DeleteFulfillmentUseCase(FulfillmentStore fulfillmentStore) {
    this.fulfillmentStore = fulfillmentStore;
  }

  @Override
  public void delete(Long id) {
    boolean deleted = fulfillmentStore.remove(id);
    if (!deleted) {
      throw FulfillmentNotFoundException.byId(id);
    }
  }
}
