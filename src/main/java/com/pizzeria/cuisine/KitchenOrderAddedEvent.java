package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.repository.ports.RepositoryAddEvent;
import lombok.Value;

@Value
final class KitchenOrderAddedEvent implements KitchenOrderEvent, RepositoryAddEvent {
    ReferenceCommandeCuisine ref;
    CommandeCuisine.OrderState state;
}
