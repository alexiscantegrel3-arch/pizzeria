package com.pizzeria.commandes;

import com.pizzeria.infrastructure.repository.ports.Depot;
import com.pizzeria.paiements.PaymentReference;

/**
 * @author Matt Stine
 */
interface OnlineOrderRepository extends Depot<OnlineOrderReference, OnlineOrder, OnlineOrder.OrderState, OnlineOrderEvent, OnlineOrderAddedEvent> {
    void add(OnlineOrder onlineOrder);

    OnlineOrderReference nextIdentity();

    OnlineOrder findByRef(OnlineOrderReference ref);

    OnlineOrder findByPaymentRef(PaymentReference paymentRef);
}
