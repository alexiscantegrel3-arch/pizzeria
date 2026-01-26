package com.pizzeria.infrastructure.events.ports;

/**
 * @author Matt Stine
 */
public interface EventHandler {
    void handleEvent(Event e);
}
