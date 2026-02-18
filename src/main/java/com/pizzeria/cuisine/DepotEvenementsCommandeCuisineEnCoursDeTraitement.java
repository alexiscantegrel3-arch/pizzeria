package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.infrastructure.repository.adapters.DepotEvenementsEnCoursDeTraitement;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;

import java.util.HashMap;
import java.util.Map;

/**
 * Dépôt d'événements Commande Cuisine en cours de traitement
 */
final class DepotEvenementsCommandeCuisineEnCoursDeTraitement extends DepotEvenementsEnCoursDeTraitement<ReferenceCommandeCuisine, CommandeCuisine, CommandeCuisine.EtatCommande, EvenementCommandeCuisine, EvenementCommandeCuisineAjoutee> implements DepotCommandeCuisine {
    Map<ReferenceCommandeEnLigne,ReferenceCommandeCuisine> index = new HashMap<>();
    DepotEvenementsCommandeCuisineEnCoursDeTraitement(JournalDesEvenements journalDesEvenements, Theme theme) {
        super(journalDesEvenements,
                ReferenceCommandeCuisine.class,
                CommandeCuisine.class,
                CommandeCuisine.EtatCommande.class,
                EvenementCommandeCuisineAjoutee.class,
                theme);
        journalDesEvenements.souscrire(theme,evenement ->{
            if(evenement instanceof EvenementCommandeCuisineAjoutee){
                EvenementCommandeCuisineAjoutee e = (EvenementCommandeCuisineAjoutee) evenement;
                index.put(e.getState().getRefEnLigne(),e.getRef());
            }
        });
    }

    @Override
    public CommandeCuisine rechercheParReferenceDeCommandeEnLigne(
            ReferenceCommandeEnLigne onlineOrderRef) {
        ReferenceCommandeCuisine refCuisine = index.get(onlineOrderRef);

        if (refCuisine == null) {
            return null;
        }

        return findByRef(refCuisine);
    }

}
