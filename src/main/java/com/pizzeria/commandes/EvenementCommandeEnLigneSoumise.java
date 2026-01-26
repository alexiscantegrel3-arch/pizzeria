package com.pizzeria.commandes;

import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
final class EvenementCommandeEnLigneSoumise implements EvenementCommandeEnLigne {
    ReferenceCommandeEnLigne ref;
}
