package com.pizzeria.commandes;

import com.pizzeria.infrastructure.events.ports.EventLog;
import com.pizzeria.infrastructure.events.ports.Topic;
import com.pizzeria.infrastructure.repository.adapters.InProcessEventSourcedRepository;
import com.pizzeria.paiements.PaymentReference;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Matt Stine
 */
final class InProcessEventSourcedOnlineOrderRepository extends InProcessEventSourcedRepository<OnlineOrderReference, OnlineOrder, OnlineOrder.OrderState, OnlineOrderEvent, OnlineOrderAddedEvent> implements OnlineOrderRepository {

    private final Map<PaymentReference, OnlineOrderReference> paymentRefToOrderRef;

    InProcessEventSourcedOnlineOrderRepository(EventLog eventLog,
                                               Topic topic) {
        super(eventLog, OnlineOrderReference.class, OnlineOrder.class, OnlineOrder.OrderState.class, OnlineOrderAddedEvent.class, topic);

        paymentRefToOrderRef = new HashMap<>();

        eventLog.subscribe(topic, (e) -> {
            if (e instanceof PaymentRefAssignedEvent) {
                @SuppressWarnings("SpellCheckingInspection")
                PaymentRefAssignedEvent prae = (PaymentRefAssignedEvent) e;
                this.paymentRefToOrderRef.put(prae.getPaymentRef(), prae.getRef());
            }
        });
    }

    @Override
    public OnlineOrder findByPaymentRef(PaymentReference paymentRef) {
        OnlineOrderReference ref = paymentRefToOrderRef.get(paymentRef);
        if (ref != null) {
            return this.findByRef(ref);
        }
        return null;
    }
}
