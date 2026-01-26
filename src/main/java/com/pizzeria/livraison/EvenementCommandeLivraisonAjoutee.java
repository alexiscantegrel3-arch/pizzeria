package com.pizzeria.livraison;

import com.pizzeria.infrastructure.repository.ports.DepotAjouterEvenement;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
final class EvenementCommandeLivraisonAjoutee implements EvenementCommandeLivraison, DepotAjouterEvenement {
	ReferenceCommandeLivraison ref;
	CommandeLivraison.OrderState state;
}
