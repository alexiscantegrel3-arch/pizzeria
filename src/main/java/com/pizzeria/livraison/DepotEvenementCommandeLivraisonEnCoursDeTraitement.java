package com.pizzeria.livraison;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.infrastructure.repository.adapters.DepotEvenementsEnCoursDeTraitement;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Matt Stine
 */
final class DepotEvenementCommandeLivraisonEnCoursDeTraitement extends DepotEvenementsEnCoursDeTraitement<ReferenceCommandeLivraison, CommandeLivraison, CommandeLivraison.OrderState, EvenementCommandeLivraison, EvenementCommandeLivraisonAjoutee> implements DepotCommandeLivraison {

	private final Map<ReferenceCommandeCuisine, ReferenceCommandeLivraison> index = new HashMap<>();
	private final JournalDesEvenements journalDesEvenements;

	DepotEvenementCommandeLivraisonEnCoursDeTraitement(JournalDesEvenements journalDesEvenements, Theme theme) {
		super(journalDesEvenements,
				ReferenceCommandeLivraison.class,
				CommandeLivraison.class,
				CommandeLivraison.OrderState.class,
				EvenementCommandeLivraisonAjoutee.class,
				theme);
		this.journalDesEvenements = journalDesEvenements;

		journalDesEvenements.souscrire(theme, evenement -> {
			if (evenement instanceof EvenementCommandeLivraisonAjoutee) {
				EvenementCommandeLivraisonAjoutee e = (EvenementCommandeLivraisonAjoutee) evenement;
				index.put(e.getState().getKitchenOrderRef(), e.getRef());
			}
		});
	}

	@Override
	public CommandeLivraison findByKitchenOrderRef(ReferenceCommandeCuisine referenceCommandeCuisine) {
		ReferenceCommandeLivraison refLivraison = index.get(referenceCommandeCuisine);
		if (refLivraison == null) return null;
		return findByRef(refLivraison);
	}
}