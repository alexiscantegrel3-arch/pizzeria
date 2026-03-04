package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.infrastructure.repository.adapters.DepotEvenementsEnCoursDeTraitement;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Dépôt d'événements Commande Cuisine en cours de traitement
 */
final class DepotEvenementsCommandeCuisineEnCoursDeTraitement extends DepotEvenementsEnCoursDeTraitement<ReferenceCommandeCuisine, CommandeCuisine, CommandeCuisine.EtatCommande, EvenementCommandeCuisine, EvenementCommandeCuisineAjoutee> implements DepotCommandeCuisine {
    Map<ReferenceCommandeEnLigne, ReferenceCommandeCuisine> index = new HashMap<>();
    private final JournalDesEvenements journalDesEvenements;

    DepotEvenementsCommandeCuisineEnCoursDeTraitement(JournalDesEvenements journalDesEvenements, Theme theme) {
        super(journalDesEvenements,
                ReferenceCommandeCuisine.class,
                CommandeCuisine.class,
                CommandeCuisine.EtatCommande.class,
                EvenementCommandeCuisineAjoutee.class,
                theme);
        this.journalDesEvenements = journalDesEvenements;
        journalDesEvenements.souscrire(theme, evenement -> {
            if (evenement instanceof EvenementCommandeCuisineAjoutee) {
                EvenementCommandeCuisineAjoutee e = (EvenementCommandeCuisineAjoutee) evenement;
                index.put(e.getState().getRefEnLigne(), e.getRef());
            }
        });
    }

    @Override
    public CommandeCuisine findByRef(ReferenceCommandeCuisine ref) {
        CommandeCuisine source = super.findByRef(ref);
        // Reconstruire avec le vrai journalDesEvenements (identite() retourne IDENTITY)
        CommandeCuisine.CommandeCuisineBuilder builder = CommandeCuisine.builder()
                .ref(source.getRef())
                .onlineOrderRef(source.getOnlineOrderRef())
                .journalDesEvenements(journalDesEvenements);
        for (CommandeCuisine.Pizza pizza : source.getPizzas()) {
            builder.pizza(pizza);
        }
        CommandeCuisine rehydrated = builder.build();
        // Restaurer l'état (@NonFinal donc accessible par réflexion)
        try {
            Field etatField = CommandeCuisine.class.getDeclaredField("etat");
            etatField.setAccessible(true);
            etatField.set(rehydrated, source.getEtat());
        } catch (NoSuchFieldException | IllegalAccessException ex) {
            throw new IllegalStateException("Impossible de restaurer l'état de la commande cuisine", ex);
        }
        return rehydrated;
    }

    @Override
    public CommandeCuisine rechercheParReferenceDeCommandeEnLigne(ReferenceCommandeEnLigne onlineOrderRef) {
        ReferenceCommandeCuisine refCuisine = index.get(onlineOrderRef);
        if (refCuisine == null) {
            return null;
        }
        return findByRef(refCuisine);
    }
}