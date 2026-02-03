package com.pizzeria.paiements;

import com.pizzeria.infrastructure.domain.valuetypes.Montant;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;

/**
 * @author Matt Stine
 */
final class ServicePaymentDefaut implements ServicePaiement {
    private final ProcesseurDePaiement processeur;
    private final DepotPaiement depot;
    private final JournalDesEvenements journalDesEvenements;

    ServicePaymentDefaut(ProcesseurDePaiement processeur, DepotPaiement depot, JournalDesEvenements journalDesEvenements) {
        this.processeur = processeur;
        this.depot = depot;
        this.journalDesEvenements = journalDesEvenements;

        journalDesEvenements.souscrire(new Theme("payment_processor"), (e) -> {
            if (e instanceof PaymentProcessedEvent) {
                PaymentProcessedEvent ppe = (PaymentProcessedEvent) e;
                if (ppe.isSuccessful()) {
                    markPaymentSuccessful(ppe.getRef());
                } else if (ppe.isFailed()) {
                    markPaymentFailed(ppe.getRef());
                }
            }
        });
    }

    @Override
    public ReferencePaiement createPaymentOf(Montant montant) {
        ReferencePaiement ref = depot.nextIdentity();

        Paiement paiement = Paiement.builder()
                .montant(montant)
                .ref(ref)
                .processeurDePaiement(processeur)
                .journalDesEvenements(journalDesEvenements)
                .build();

        depot.add(paiement);

        return ref;
    }

    @Override
    public void requestPaymentFor(ReferencePaiement ref) {
        Paiement paiement = depot.findByRef(ref);
        paiement.request();
    }

    private void markPaymentSuccessful(ReferencePaiement ref) {
        Paiement paiement = depot.findByRef(ref);
        paiement.markSuccessful();
    }

    private void markPaymentFailed(ReferencePaiement ref) {
        Paiement paiement = depot.findByRef(ref);
        paiement.markFailed();
    }
}
