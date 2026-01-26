package com.pizzeria.commandes;

import com.pizzeria.paiements.ReferencePaiement;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
final class EvenementReferencePaiementAffectee implements EvenementCommandeEnLigne {
    ReferenceCommandeEnLigne ref;
    ReferencePaiement paymentRef;
}
