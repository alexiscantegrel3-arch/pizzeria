package com.pizzeria.commandes;

import com.pizzeria.infrastructure.domain.valuetypes.Amount;
import com.pizzeria.infrastructure.events.ports.EventLog;
import com.pizzeria.infrastructure.events.ports.Topic;
import com.pizzeria.paiements.PaymentReference;
import com.pizzeria.paiements.ServicePaiement;
import com.pizzeria.paiements.PaymentSuccessfulEvent;

/**
 * @author Matt Stine
 */
final class DefaultOrderingService implements OrderingService {
    private final EventLog eventLog;
    private final OnlineOrderRepository repository;
    private final ServicePaiement servicePaiement;

    DefaultOrderingService(EventLog eventLog, OnlineOrderRepository repository, ServicePaiement servicePaiement) {
        this.eventLog = eventLog;
        this.repository = repository;
        this.servicePaiement = servicePaiement;

        eventLog.subscribe(new Topic("payments"), e -> {
            if (e instanceof PaymentSuccessfulEvent) {
                PaymentSuccessfulEvent pse = (PaymentSuccessfulEvent) e;
                this.markOrderPaid(pse.getRef());
            }
        });
    }

    @Override
    public OnlineOrderReference createOrder(OnlineOrder.Type type) {
        OnlineOrderReference ref = repository.nextIdentity();

        OnlineOrder order = OnlineOrder.builder().type(type)
                .eventLog(eventLog)
                .ref(ref)
                .build();

        repository.add(order);

        return ref;
    }

    @Override
    public void addPizza(OnlineOrderReference ref, Pizza pizza) {
        OnlineOrder onlineOrder = repository.findByRef(ref);
        onlineOrder.addPizza(pizza);
    }

    @Override
    public void requestPayment(OnlineOrderReference ref) {
        PaymentReference paymentRef = servicePaiement.createPaymentOf(Amount.of(10, 0));
        servicePaiement.requestPaymentFor(paymentRef);
        OnlineOrder onlineOrder = repository.findByRef(ref);
        onlineOrder.assignPaymentRef(paymentRef);
    }

    @Override
    public OnlineOrder findByRef(OnlineOrderReference ref) {
        return repository.findByRef(ref);
    }

    private void markOrderPaid(PaymentReference paymentRef) {
        OnlineOrder onlineOrder = repository.findByPaymentRef(paymentRef);
        onlineOrder.markPaid();
    }
}
