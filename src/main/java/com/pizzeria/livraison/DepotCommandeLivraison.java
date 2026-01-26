package com.pizzeria.livraison;

import com.pizzeria.infrastructure.repository.ports.Depot;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;

/**
 * @author Matt Stine
 */
interface DepotCommandeLivraison extends Depot<ReferenceCommandeLivraison, CommandeLivraison, CommandeLivraison.OrderState, EvenementCommandeLivraison, EvenementCommandeLivraisonAjoutee> {
	CommandeLivraison findByKitchenOrderRef(ReferenceCommandeCuisine kitchenOrderRef);
}
