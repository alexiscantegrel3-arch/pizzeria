package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.events.ports.EventLog;
import com.pizzeria.infrastructure.events.ports.Topic;
import com.pizzeria.infrastructure.repository.adapters.InProcessEventSourcedRepository;
import com.pizzeria.commandes.OnlineOrderReference;

final class InProcessEventSourcedKitchenOrderRepository extends InProcessEventSourcedRepository<ReferenceCommandeCuisine, CommandeCuisine, CommandeCuisine.OrderState, KitchenOrderEvent, KitchenOrderAddedEvent> implements DepotCommandeCuisine {

    InProcessEventSourcedKitchenOrderRepository(EventLog eventLog, Topic topic) {
        super(eventLog,
                ReferenceCommandeCuisine.class,
                CommandeCuisine.class,
                CommandeCuisine.OrderState.class,
                KitchenOrderAddedEvent.class,
                topic);
    }

    @Override
    public CommandeCuisine findByOnlineOrderRef(OnlineOrderReference onlineOrderRef) {
        return null;
    }
}
