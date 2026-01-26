package com.pizzeria.commandes;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
@AllArgsConstructor(access = AccessLevel.PACKAGE)
final class PizzaAddedEvent implements OnlineOrderEvent {
    private final OnlineOrderReference ref;
    private final Pizza pizza;
}
