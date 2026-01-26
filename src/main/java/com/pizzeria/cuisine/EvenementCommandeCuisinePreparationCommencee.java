package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.ports.Evenement;
import lombok.Value;

@Value
final class EvenementCommandeCuisinePreparationCommencee implements Evenement, EvenementCommandeCuisine {
    ReferenceCommandeCuisine ref;
}
