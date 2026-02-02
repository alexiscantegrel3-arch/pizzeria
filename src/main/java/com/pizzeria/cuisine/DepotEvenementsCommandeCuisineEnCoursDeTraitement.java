package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.infrastructure.repository.adapters.DepotEvenementsEnCoursDeTraitement;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;

/**
 * Dépôt d'événements Commande Cuisine en cours de traitement
 */
final class DepotEvenementsCommandeCuisineEnCoursDeTraitement extends DepotEvenementsEnCoursDeTraitement<ReferenceCommandeCuisine, CommandeCuisine, CommandeCuisine.EtatCommande, EvenementCommandeCuisine, EvenementCommandeCuisineAjoutee> implements DepotCommandeCuisine {

    DepotEvenementsCommandeCuisineEnCoursDeTraitement(JournalDesEvenements journalDesEvenements, Theme theme) {
        super(journalDesEvenements,
                ReferenceCommandeCuisine.class,
                CommandeCuisine.class,
                CommandeCuisine.EtatCommande.class,
                EvenementCommandeCuisineAjoutee.class,
                theme);
    }

    @Override
    public CommandeCuisine rechercheParReferenceDeCommandeEnLigne(ReferenceCommandeEnLigne onlineOrderRef) {
        return null;
    }
}
