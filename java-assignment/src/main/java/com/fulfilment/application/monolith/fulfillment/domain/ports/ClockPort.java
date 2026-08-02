package com.fulfilment.application.monolith.fulfillment.domain.ports;

import java.time.LocalDateTime;

public interface ClockPort {
  LocalDateTime now();
}
