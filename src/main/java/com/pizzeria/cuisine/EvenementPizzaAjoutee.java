package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.repository.ports.DepotAjouterEvenement;
import lombok.Value;

@Value
final class EvenementPizzaAjoutee implements EvenementPizza, DepotAjouterEvenement {
    ReferencePizza ref;
    Pizza.EtatPizza state;
}
