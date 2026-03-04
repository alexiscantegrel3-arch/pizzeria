package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.repository.ports.Depot;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;

public interface DepotCommandeCuisine extends Depot<ReferenceCommandeCuisine, CommandeCuisine, CommandeCuisine.EtatCommande, EvenementCommandeCuisine, EvenementCommandeCuisineAjoutee> {
    CommandeCuisine rechercheParReferenceDeCommandeEnLigne(ReferenceCommandeEnLigne onlineOrderRef);
}
