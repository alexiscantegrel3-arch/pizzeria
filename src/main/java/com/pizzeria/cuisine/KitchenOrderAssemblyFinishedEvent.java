package com.pizzeria.cuisine;

import lombok.Value;

@Value
public final class KitchenOrderAssemblyFinishedEvent implements KitchenOrderEvent {
    ReferenceCommandeCuisine ref;
}
