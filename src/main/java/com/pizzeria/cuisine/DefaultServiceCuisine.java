package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.events.ports.EventLog;
import com.pizzeria.commandes.OnlineOrderReference;
import com.pizzeria.commandes.OrderingService;
import lombok.Value;

import java.util.Set;

@Value
final class DefaultServiceCuisine implements ServiceCuisine {
	EventLog eventLog;
	DepotCommandeCuisine depotCommandeCuisine;
	DepotPizza depotPizza;
	OrderingService orderingService;

	DefaultServiceCuisine(EventLog eventLog, DepotCommandeCuisine depotCommandeCuisine, DepotPizza depotPizza, OrderingService orderingService) {
		this.depotCommandeCuisine = depotCommandeCuisine;
		this.eventLog = eventLog;
		this.depotPizza = depotPizza;
		this.orderingService = orderingService;
	}

	@Override
	public void startOrderPrep(ReferenceCommandeCuisine kitchenOrderRef) {
	}

	@Override
	public void finishPizzaPrep(ReferencePizza ref) {
	}

	@Override
	public void removePizzaFromOven(ReferencePizza ref) {
	}

	@Override
	public CommandeCuisine findKitchenOrderByRef(ReferenceCommandeCuisine kitchenOrderRef) {
		return null;
	}

	@Override
	public CommandeCuisine findKitchenOrderByOnlineOrderRef(OnlineOrderReference onlineOrderRef) {
		return null;
	}

	@Override
	public Pizza findPizzaByRef(ReferencePizza ref) {
		return null;
	}

	@Override
	public Set<Pizza> findPizzasByKitchenOrderRef(ReferenceCommandeCuisine kitchenOrderRef) {
		return null;
	}

}
