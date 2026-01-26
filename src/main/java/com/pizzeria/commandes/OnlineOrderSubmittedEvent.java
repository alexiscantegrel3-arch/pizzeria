package com.pizzeria.commandes;

import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
final class OnlineOrderSubmittedEvent implements OnlineOrderEvent {
    OnlineOrderReference ref;
}
