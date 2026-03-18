package com.pizzeria.cuisine;

import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import org.jmolecules.ddd.annotation.Service;

import java.util.Set;

/**
 * @author Matt Stine
 */
@Service
public interface ServiceCuisine {
	void commencerPreparationCommande(ReferenceCommandeCuisine kitchenOrderRef);

	void terminerPreparationPizza(ReferencePizza ref);

	void retirerPizzaDuFour(ReferencePizza ref);

	CommandeCuisine findKitchenOrderByOnlineOrderRef(ReferenceCommandeEnLigne onlineOrderRef);

	CommandeCuisine findKitchenOrderByRef(ReferenceCommandeCuisine kitchenOrderRef);

	Pizza findPizzaByRef(ReferencePizza ref);

	Set<Pizza> findPizzasByKitchenOrderRef(ReferenceCommandeCuisine kitchenOrderRef);
}
