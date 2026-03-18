package com.pizzeria.commandes;

import com.pizzeria.infrastructure.repository.ports.Depot;
import com.pizzeria.paiements.ReferencePaiement;
import org.jmolecules.ddd.annotation.Repository;

/**
 * @author Matt Stine
 */
@Repository
interface DepotCommandeEnLigne extends Depot<ReferenceCommandeEnLigne, CommandeEnLigne, CommandeEnLigne.EtatCommande, EvenementCommandeEnLigne, EvenementCommandeEnLigneAjoutee> {
    void add(CommandeEnLigne commandeEnLigne);

    ReferenceCommandeEnLigne nextIdentity();

    CommandeEnLigne findByRef(ReferenceCommandeEnLigne ref);

    CommandeEnLigne findByPaymentRef(ReferencePaiement paymentRef);
}
