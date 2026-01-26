package com.pizzeria.cuisine;

import lombok.Value;

@Value
public final class EvenementCommandeCuisineAssemblageFini implements EvenementCommandeCuisine {
    ReferenceCommandeCuisine ref;
}
