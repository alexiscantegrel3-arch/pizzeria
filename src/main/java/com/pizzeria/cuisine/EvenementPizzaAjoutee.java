package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.repository.ports.RepositoryAddEvent;
import lombok.Value;

@Value
final class EvenementPizzaAjoutee implements EvenementPizza, RepositoryAddEvent {
    ReferencePizza ref;
    Pizza.EtatPizza state;
}
