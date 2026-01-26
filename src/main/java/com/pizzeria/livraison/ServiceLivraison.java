package com.pizzeria.livraison;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;
import com.pizzeria.cuisine.ServiceCuisine;
import com.pizzeria.commandes.ServiceCommandes;

/**
 * @author Matt Stine
 */
final class ServiceLivraison {
	private final JournalDesEvenements journalDesEvenements;
	private final DepotCommandeLivraison depotCommandeLivraison;
	private final ServiceCommandes serviceCommandes;
	private final ServiceCuisine serviceCuisine;

	ServiceLivraison(JournalDesEvenements journalDesEvenements, DepotCommandeLivraison depotCommandeLivraison, ServiceCommandes serviceCommandes, ServiceCuisine serviceCuisine) {
		this.journalDesEvenements = journalDesEvenements;
		this.depotCommandeLivraison = depotCommandeLivraison;
		this.serviceCommandes = serviceCommandes;
		this.serviceCuisine = serviceCuisine;
	}

	CommandeLivraison findDeliveryOrderByKitchenOrderRef(ReferenceCommandeCuisine kitchenOrderRef) {
		return null;
	}
}
