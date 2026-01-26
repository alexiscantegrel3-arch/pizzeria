package com.pizzeria.commandes;

public interface ServiceCommandes {
    ReferenceCommandeEnLigne createOrder(CommandeEnLigne.Type type);

    void ajouterPizza(ReferenceCommandeEnLigne ref, Pizza pizza);

    void requestPayment(ReferenceCommandeEnLigne ref);

    CommandeEnLigne findByRef(ReferenceCommandeEnLigne ref);
}
