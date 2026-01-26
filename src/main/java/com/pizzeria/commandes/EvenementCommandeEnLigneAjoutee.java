package com.pizzeria.commandes;

import com.pizzeria.infrastructure.repository.ports.DepotAjouterEvenement;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
final class EvenementCommandeEnLigneAjoutee implements EvenementCommandeEnLigne, DepotAjouterEvenement {
    ReferenceCommandeEnLigne ref;
    CommandeEnLigne.EtatCommande etatCommande;
}
