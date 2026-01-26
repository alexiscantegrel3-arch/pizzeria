package com.pizzeria.commandes;

import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
public final class EvenementCommandeEnLignePayee implements EvenementCommandeEnLigne {
    ReferenceCommandeEnLigne ref;
}
