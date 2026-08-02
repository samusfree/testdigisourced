package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;

/**
 * Propagates {@link Store} changes to the legacy system, but only after the originating transaction
 * has committed successfully. Using {@code TransactionPhase.AFTER_SUCCESS} means the container drops
 * the event on rollback, guaranteeing the legacy system receives only confirmed, persisted data.
 */
@ApplicationScoped
public class StoreLegacySyncObserver {

  @Inject LegacyStoreManagerGateway legacyStoreManagerGateway;

  void onStoreChanged(@Observes(during = TransactionPhase.AFTER_SUCCESS) StoreChangedEvent event) {
    switch (event.type()) {
      case CREATED -> legacyStoreManagerGateway.createStoreOnLegacySystem(event.store());
      case UPDATED -> legacyStoreManagerGateway.updateStoreOnLegacySystem(event.store());
    }
  }
}
