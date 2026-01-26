package com.pizzeria.commandes;

import com.pizzeria.infrastructure.repository.ports.RepositoryAddEvent;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
final class OnlineOrderAddedEvent implements OnlineOrderEvent, RepositoryAddEvent {
    OnlineOrderReference ref;
    OnlineOrder.OrderState orderState;
}
