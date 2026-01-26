package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.repository.ports.Depot;
import com.pizzeria.commandes.OnlineOrderReference;

interface DepotCommandeCuisine extends Depot<ReferenceCommandeCuisine, CommandeCuisine, CommandeCuisine.OrderState, KitchenOrderEvent, KitchenOrderAddedEvent> {
    CommandeCuisine findByOnlineOrderRef(OnlineOrderReference onlineOrderRef);
}
