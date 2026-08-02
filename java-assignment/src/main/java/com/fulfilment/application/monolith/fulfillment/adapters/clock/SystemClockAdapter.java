package com.fulfilment.application.monolith.fulfillment.adapters.clock;

import com.fulfilment.application.monolith.fulfillment.domain.ports.ClockPort;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;

@ApplicationScoped
public class SystemClockAdapter implements ClockPort {

  @Override
  public LocalDateTime now() {
    return LocalDateTime.now();
  }
}
