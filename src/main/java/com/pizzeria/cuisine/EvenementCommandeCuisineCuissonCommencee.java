package com.pizzeria.cuisine;

import lombok.Value;

@Value
final class EvenementCommandeCuisineCuissonCommencee implements EvenementCommandeCuisine {
    ReferenceCommandeCuisine ref;
}
