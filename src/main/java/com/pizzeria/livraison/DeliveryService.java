package com.pizzeria.livraison;

import com.pizzeria.infrastructure.events.ports.EventLog;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;
import com.pizzeria.cuisine.ServiceCuisine;
import com.pizzeria.commandes.OrderingService;

/**
 * @author Matt Stine
 */
final class DeliveryService {
	private final EventLog eventLog;
	private final DeliveryOrderRepository deliveryOrderRepository;
	private final OrderingService orderingService;
	private final ServiceCuisine serviceCuisine;

	DeliveryService(EventLog eventLog, DeliveryOrderRepository deliveryOrderRepository, OrderingService orderingService, ServiceCuisine serviceCuisine) {
		this.eventLog = eventLog;
		this.deliveryOrderRepository = deliveryOrderRepository;
		this.orderingService = orderingService;
		this.serviceCuisine = serviceCuisine;
	}

	DeliveryOrder findDeliveryOrderByKitchenOrderRef(ReferenceCommandeCuisine kitchenOrderRef) {
		return null;
	}
}
