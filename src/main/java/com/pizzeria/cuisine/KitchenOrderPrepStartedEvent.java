package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.events.ports.Event;
import lombok.Value;

@Value
final class KitchenOrderPrepStartedEvent implements Event, KitchenOrderEvent {
    ReferenceCommandeCuisine ref;
}
