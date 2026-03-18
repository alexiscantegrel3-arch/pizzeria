package com.pizzeria.livraison;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.cuisine.CommandeCuisine;
import com.pizzeria.cuisine.EvenementCommandeCuisineAssemblageFini;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;
import com.pizzeria.cuisine.ServiceCuisine;
import com.pizzeria.commandes.CommandeEnLigne;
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

		journalDesEvenements.souscrire(new Theme("commandes-cuisine"), evenement -> {
			if (evenement instanceof EvenementCommandeCuisineAssemblageFini) {
				EvenementCommandeCuisineAssemblageFini event = (EvenementCommandeCuisineAssemblageFini) evenement;

				CommandeCuisine commandeCuisine = serviceCuisine.findKitchenOrderByRef(event.getRef());
				CommandeEnLigne commandeEnLigne = serviceCommandes.findByRef(commandeCuisine.getOnlineOrderRef());

				CommandeLivraison.CommandeLivraisonBuilder builder = CommandeLivraison.builder()
						.ref(depotCommandeLivraison.nextIdentity())
						.kitchenOrderRef(commandeCuisine.getRef())
						.onlineOrderRef(commandeEnLigne.getRef())
						.journalDesEvenements(journalDesEvenements);

				for (CommandeCuisine.Pizza pizza : commandeCuisine.getPizzas()) {
					CommandeLivraison.Pizza.Size size = convertirTaille(pizza.getTaille());
					builder.pizza(CommandeLivraison.Pizza.builder().size(size).build());
				}

				depotCommandeLivraison.add(builder.build());
			}
		});
	}

	CommandeLivraison findDeliveryOrderByKitchenOrderRef(ReferenceCommandeCuisine kitchenOrderRef) {
		return depotCommandeLivraison.findByKitchenOrderRef(kitchenOrderRef);
	}

	private CommandeLivraison.Pizza.Size convertirTaille(CommandeCuisine.Pizza.Taille taille) {
		switch (taille) {
			case PETITE: return CommandeLivraison.Pizza.Size.SMALL;
			case GRANDE: return CommandeLivraison.Pizza.Size.LARGE;
			default: return CommandeLivraison.Pizza.Size.MEDIUM;
		}
	}
}