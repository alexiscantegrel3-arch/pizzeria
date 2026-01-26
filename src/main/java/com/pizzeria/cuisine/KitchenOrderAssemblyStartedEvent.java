package com.pizzeria.cuisine;

import lombok.Value;

@Value
final class KitchenOrderAssemblyStartedEvent implements KitchenOrderEvent {
    ReferenceCommandeCuisine ref;
}
