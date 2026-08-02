package com.fulfilment.application.monolith.fulfillment.domain.usecases;

import com.fulfilment.application.monolith.fulfillment.domain.models.Fulfillment;
import com.fulfilment.application.monolith.fulfillment.domain.ports.FulfillmentStore;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class ListFulfillmentUseCase {

  private final FulfillmentStore fulfillmentStore;

  public ListFulfillmentUseCase(FulfillmentStore fulfillmentStore) {
    this.fulfillmentStore = fulfillmentStore;
  }

  public List<Fulfillment> list(Long storeId, String businessUnitCode) {
    return fulfillmentStore.findByFilter(storeId, businessUnitCode);
  }
}
