package com.pizzeria.livraison;

import com.pizzeria.infrastructure.repository.ports.RepositoryAddEvent;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
final class DeliveryOrderAddedEvent implements DeliveryOrderEvent, RepositoryAddEvent {
	DeliveryOrderReference ref;
	DeliveryOrder.OrderState state;
}
