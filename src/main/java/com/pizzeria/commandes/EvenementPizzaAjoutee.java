package com.pizzeria.commandes;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
@AllArgsConstructor(access = AccessLevel.PACKAGE)
final class EvenementPizzaAjoutee implements EvenementCommandeEnLigne {
    private final ReferenceCommandeEnLigne ref;
    private final Pizza pizza;
}
