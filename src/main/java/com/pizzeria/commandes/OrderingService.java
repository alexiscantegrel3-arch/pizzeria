package com.pizzeria.commandes;

public interface OrderingService {
    OnlineOrderReference createOrder(OnlineOrder.Type type);

    void addPizza(OnlineOrderReference ref, Pizza pizza);

    void requestPayment(OnlineOrderReference ref);

    OnlineOrder findByRef(OnlineOrderReference ref);
}
