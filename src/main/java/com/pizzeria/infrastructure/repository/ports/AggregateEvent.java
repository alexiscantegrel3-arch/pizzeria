package com.pizzeria.infrastructure.repository.ports;

import com.pizzeria.infrastructure.events.ports.Event;

/**
 * @author Matt Stine
 */
public interface AggregateEvent extends Event {
    @SuppressWarnings("EmptyMethod")
    Reference getRef();
}
