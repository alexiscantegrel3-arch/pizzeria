package com.pizzeria.paiements;

import com.pizzeria.infrastructure.domain.valuetypes.Montant;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;

/**
 * @author Matt Stine
 */
final class DefaultPaymentService implements ServicePaiement {
    private final ProcesseurDePaiement processor;
    private final DepotPaiement repository;
    private final JournalDesEvenements journalDesEvenements;

    DefaultPaymentService(ProcesseurDePaiement processor, DepotPaiement repository, JournalDesEvenements journalDesEvenements) {
        this.processor = processor;
        this.repository = repository;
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
        ReferencePaiement ref = repository.nextIdentity();

        Paiement paiement = Paiement.builder()
                .montant(montant)
                .ref(ref)
                .processeurDePaiement(processor)
                .journalDesEvenements(journalDesEvenements)
                .build();

        repository.add(paiement);

        return ref;
    }

    @Override
    public void requestPaymentFor(ReferencePaiement ref) {
        Paiement paiement = repository.findByRef(ref);
        paiement.request();
    }

    private void markPaymentSuccessful(ReferencePaiement ref) {
        Paiement paiement = repository.findByRef(ref);
        paiement.markSuccessful();
    }

    private void markPaymentFailed(ReferencePaiement ref) {
        Paiement paiement = repository.findByRef(ref);
        paiement.markFailed();
    }
}
