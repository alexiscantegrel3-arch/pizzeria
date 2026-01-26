package com.pizzeria.paiements;

import com.pizzeria.infrastructure.events.ports.EventLog;
import com.pizzeria.infrastructure.events.ports.Topic;
import com.pizzeria.infrastructure.repository.adapters.InProcessEventSourcedRepository;

/**
 * @author Matt Stine
 */
final class InProcessEventSourcedPaymentRepository extends InProcessEventSourcedRepository<PaymentReference, Payment, Payment.PaymentState, PaymentEvent, PaymentAddedEvent> implements PaymentRepository {
    InProcessEventSourcedPaymentRepository(EventLog eventLog,
                                           Topic topic) {
        super(eventLog, PaymentReference.class, Payment.class, Payment.PaymentState.class, PaymentAddedEvent.class, topic);
    }
}
