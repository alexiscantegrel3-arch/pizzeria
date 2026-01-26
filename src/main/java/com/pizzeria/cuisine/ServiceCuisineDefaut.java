package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import com.pizzeria.commandes.ServiceCommandes;
import lombok.Value;

import java.util.Set;

@Value
final class ServiceCuisineDefaut implements ServiceCuisine {
	JournalDesEvenements journalDesEvenements;
	DepotCommandeCuisine depotCommandeCuisine;
	DepotPizza depotPizza;
	ServiceCommandes serviceCommandes;

	ServiceCuisineDefaut(JournalDesEvenements journalDesEvenements, DepotCommandeCuisine depotCommandeCuisine, DepotPizza depotPizza, ServiceCommandes serviceCommandes) {
		this.depotCommandeCuisine = depotCommandeCuisine;
		this.journalDesEvenements = journalDesEvenements;
		this.depotPizza = depotPizza;
		this.serviceCommandes = serviceCommandes;
	}

	@Override
	public void commencerPreparationCommande(ReferenceCommandeCuisine kitchenOrderRef) {
	}

	@Override
	public void terminerPreparationPizza(ReferencePizza ref) {
	}

	@Override
	public void retirerPizzaDuFour(ReferencePizza ref) {
	}

	@Override
	public CommandeCuisine findKitchenOrderByRef(ReferenceCommandeCuisine kitchenOrderRef) {
		return null;
	}

	@Override
	public CommandeCuisine findKitchenOrderByOnlineOrderRef(ReferenceCommandeEnLigne onlineOrderRef) {
		return null;
	}

	@Override
	public Pizza findPizzaByRef(ReferencePizza ref) {
		return null;
	}

	@Override
	public Set<Pizza> findPizzasByKitchenOrderRef(ReferenceCommandeCuisine kitchenOrderRef) {
		return null;
	}

}
