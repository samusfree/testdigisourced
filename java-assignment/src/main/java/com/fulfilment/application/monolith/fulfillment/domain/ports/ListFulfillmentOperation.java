package com.fulfilment.application.monolith.fulfillment.domain.ports;

import com.fulfilment.application.monolith.fulfillment.domain.models.Fulfillment;
import java.util.List;

public interface ListFulfillmentOperation {
  List<Fulfillment> list(Long storeId, String businessUnitCode);
}
