package com.pizzeria.livraison;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.infrastructure.repository.adapters.DepotEvenementsEnCoursDeTraitement;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;

/**
 * @author Matt Stine
 */
final class DepotEvenementCommandeLivraisonEnCoursDeTraitement extends DepotEvenementsEnCoursDeTraitement<ReferenceCommandeLivraison, CommandeLivraison, CommandeLivraison.OrderState, EvenementCommandeLivraison, EvenementCommandeLivraisonAjoutee> implements DepotCommandeLivraison {

	DepotEvenementCommandeLivraisonEnCoursDeTraitement(JournalDesEvenements journalDesEvenements, Theme theme) {
		super(journalDesEvenements,
				ReferenceCommandeLivraison.class,
				CommandeLivraison.class,
				CommandeLivraison.OrderState.class,
				EvenementCommandeLivraisonAjoutee.class,
				theme);
	}

	@Override
	public CommandeLivraison findByKitchenOrderRef(ReferenceCommandeCuisine referenceCommandeCuisine) {
		return null;
	}
}
