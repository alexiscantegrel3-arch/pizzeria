package com.pizzeria.commandes;

import com.pizzeria.infrastructure.domain.valuetypes.Montant;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.paiements.ReferencePaiement;
import com.pizzeria.paiements.ServicePaiement;
import com.pizzeria.paiements.PaymentSuccessfulEvent;

/**
 * @author Matt Stine
 */
final class DefaultOrderingService implements ServiceCommandes {
    private final JournalDesEvenements journalDesEvenements;
    private final DepotCommandeEnLigne repository;
    private final ServicePaiement servicePaiement;

    DefaultOrderingService(JournalDesEvenements journalDesEvenements, DepotCommandeEnLigne repository, ServicePaiement servicePaiement) {
        this.journalDesEvenements = journalDesEvenements;
        this.repository = repository;
        this.servicePaiement = servicePaiement;

        journalDesEvenements.souscrire(new Theme("paiements"), e -> {
            if (e instanceof PaymentSuccessfulEvent) {
                PaymentSuccessfulEvent pse = (PaymentSuccessfulEvent) e;
                this.markOrderPaid(pse.getRef());
            }
        });
    }

    @Override
    public ReferenceCommandeEnLigne createOrder(CommandeEnLigne.Type type) {
        ReferenceCommandeEnLigne ref = repository.nextIdentity();

        CommandeEnLigne order = CommandeEnLigne.builder().type(type)
                .journalDesEvenements(journalDesEvenements)
                .ref(ref)
                .build();

        repository.add(order);

        return ref;
    }

    @Override
    public void ajouterPizza(ReferenceCommandeEnLigne ref, Pizza pizza) {
        CommandeEnLigne commandeEnLigne = repository.findByRef(ref);
        commandeEnLigne.addPizza(pizza);
    }

    @Override
    public void requestPayment(ReferenceCommandeEnLigne ref) {
        ReferencePaiement paymentRef = servicePaiement.createPaymentOf(Montant.of(10, 0));
        servicePaiement.requestPaymentFor(paymentRef);
        CommandeEnLigne commandeEnLigne = repository.findByRef(ref);
        commandeEnLigne.assignPaymentRef(paymentRef);
    }

    @Override
    public CommandeEnLigne findByRef(ReferenceCommandeEnLigne ref) {
        return repository.findByRef(ref);
    }

    private void markOrderPaid(ReferencePaiement paymentRef) {
        CommandeEnLigne commandeEnLigne = repository.findByPaymentRef(paymentRef);
        commandeEnLigne.markPaid();
    }
}
