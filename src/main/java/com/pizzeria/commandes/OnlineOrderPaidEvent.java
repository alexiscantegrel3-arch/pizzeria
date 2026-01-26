package com.pizzeria.commandes;

import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
public final class OnlineOrderPaidEvent implements OnlineOrderEvent {
    OnlineOrderReference ref;
}
