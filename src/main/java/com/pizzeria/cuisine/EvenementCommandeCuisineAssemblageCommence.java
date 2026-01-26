package com.pizzeria.cuisine;

import lombok.Value;

@Value
final class EvenementCommandeCuisineAssemblageCommence implements EvenementCommandeCuisine {
    ReferenceCommandeCuisine ref;
}
