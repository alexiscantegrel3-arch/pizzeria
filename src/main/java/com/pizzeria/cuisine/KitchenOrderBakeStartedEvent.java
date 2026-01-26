package com.pizzeria.cuisine;

import lombok.Value;

@Value
final class KitchenOrderBakeStartedEvent implements KitchenOrderEvent {
    ReferenceCommandeCuisine ref;
}
