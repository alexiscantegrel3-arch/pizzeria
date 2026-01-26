package com.pizzeria.commandes;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.infrastructure.repository.adapters.DepotEvenementsEnCoursDeTraitement;
import com.pizzeria.paiements.ReferencePaiement;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Matt Stine
 */
final class InProcessEventSourcedOnlineOrderRepository extends DepotEvenementsEnCoursDeTraitement<ReferenceCommandeEnLigne, CommandeEnLigne, CommandeEnLigne.EtatCommande, EvenementCommandeEnLigne, EvenementCommandeEnLigneAjoutee> implements DepotCommandeEnLigne {

    private final Map<ReferencePaiement, ReferenceCommandeEnLigne> paymentRefToOrderRef;

    InProcessEventSourcedOnlineOrderRepository(JournalDesEvenements journalDesEvenements,
                                               Theme theme) {
        super(journalDesEvenements, ReferenceCommandeEnLigne.class, CommandeEnLigne.class, CommandeEnLigne.EtatCommande.class, EvenementCommandeEnLigneAjoutee.class, theme);

        paymentRefToOrderRef = new HashMap<>();

        journalDesEvenements.souscrire(theme, (e) -> {
            if (e instanceof EvenementReferencePaiementAffectee) {
                @SuppressWarnings("SpellCheckingInspection")
                EvenementReferencePaiementAffectee prae = (EvenementReferencePaiementAffectee) e;
                this.paymentRefToOrderRef.put(prae.getPaymentRef(), prae.getRef());
            }
        });
    }

    @Override
    public CommandeEnLigne findByPaymentRef(ReferencePaiement paymentRef) {
        ReferenceCommandeEnLigne ref = paymentRefToOrderRef.get(paymentRef);
        if (ref != null) {
            return this.findByRef(ref);
        }
        return null;
    }
}
