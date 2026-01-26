package com.pizzeria.livraison;

import com.pizzeria.infrastructure.events.ports.EventLog;
import com.pizzeria.infrastructure.events.ports.Topic;
import com.pizzeria.infrastructure.repository.adapters.InProcessEventSourcedRepository;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;

/**
 * @author Matt Stine
 */
final class InProcessEventSourcedDeliveryOrderRepository extends InProcessEventSourcedRepository<DeliveryOrderReference, DeliveryOrder, DeliveryOrder.OrderState, DeliveryOrderEvent, DeliveryOrderAddedEvent> implements DeliveryOrderRepository {

	InProcessEventSourcedDeliveryOrderRepository(EventLog eventLog, Topic topic) {
		super(eventLog,
				DeliveryOrderReference.class,
				DeliveryOrder.class,
				DeliveryOrder.OrderState.class,
				DeliveryOrderAddedEvent.class,
				topic);
	}

	@Override
	public DeliveryOrder findByKitchenOrderRef(ReferenceCommandeCuisine kitchenOrderRef) {
		return null;
	}
}
