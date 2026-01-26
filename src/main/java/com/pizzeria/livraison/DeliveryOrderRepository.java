package com.pizzeria.livraison;

import com.pizzeria.infrastructure.repository.ports.Depot;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;

/**
 * @author Matt Stine
 */
interface DeliveryOrderRepository extends Depot<DeliveryOrderReference, DeliveryOrder, DeliveryOrder.OrderState, DeliveryOrderEvent, DeliveryOrderAddedEvent> {
	DeliveryOrder findByKitchenOrderRef(ReferenceCommandeCuisine kitchenOrderRef);
}
