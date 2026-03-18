package com.pizzeria.livraison;

import com.pizzeria.infrastructure.repository.ports.Depot;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;
import org.jmolecules.ddd.annotation.Repository;

/**
 * @author Matt Stine
 */
@Repository
interface DepotCommandeLivraison extends Depot<ReferenceCommandeLivraison, CommandeLivraison, CommandeLivraison.OrderState, EvenementCommandeLivraison, EvenementCommandeLivraisonAjoutee> {
	CommandeLivraison findByKitchenOrderRef(ReferenceCommandeCuisine kitchenOrderRef);
}
