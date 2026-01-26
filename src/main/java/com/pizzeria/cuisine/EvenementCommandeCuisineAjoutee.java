package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.repository.ports.DepotAjouterEvenement;
import lombok.Value;

@Value
final class EvenementCommandeCuisineAjoutee implements EvenementCommandeCuisine, DepotAjouterEvenement {
    ReferenceCommandeCuisine ref;
    CommandeCuisine.EtatCommande state;
}
