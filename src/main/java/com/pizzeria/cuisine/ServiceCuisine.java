package com.pizzeria.cuisine;

import com.pizzeria.commandes.OnlineOrderReference;

import java.util.Set;

/**
 * @author Matt Stine
 */
public interface ServiceCuisine {
	void startOrderPrep(ReferenceCommandeCuisine kitchenOrderRef);

	void finishPizzaPrep(ReferencePizza ref);

	void removePizzaFromOven(ReferencePizza ref);

	CommandeCuisine findKitchenOrderByOnlineOrderRef(OnlineOrderReference onlineOrderRef);

	CommandeCuisine findKitchenOrderByRef(ReferenceCommandeCuisine kitchenOrderRef);

	Pizza findPizzaByRef(ReferencePizza ref);

	Set<Pizza> findPizzasByKitchenOrderRef(ReferenceCommandeCuisine kitchenOrderRef);
}
