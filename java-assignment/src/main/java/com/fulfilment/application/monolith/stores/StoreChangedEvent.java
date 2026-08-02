package com.fulfilment.application.monolith.stores;

/**
 * Domain event fired when a {@link Store} is created or updated. It is fired inside the request
 * transaction but observed only after a successful commit, so downstream (legacy) synchronization
 * never sees data that was rolled back.
 */
public record StoreChangedEvent(Store store, StoreChangeType type) {}
