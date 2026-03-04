package com.pizzeria.paiements;

import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import com.pizzeria.commandes.ServiceCommandes;
import com.pizzeria.cuisine.*;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.repository.ports.Depot;

import java.util.Set;

final class ServiceCuisineDefaut implements ServiceCuisine {
    private final DepotCommandeCuisine depotCommandeCuisine;
    private final JournalDesEvenements journalDesEvenements;
    private final DepotPizza depotPizza;
    private final ServiceCommandes serviceCommandes;

    ServiceCuisineDefaut(DepotCommandeCuisine depotCommandeCuisine,JournalDesEvenements journalDesEvenements,DepotPizza depotPizza,ServiceCommandes serviceCommandes){
        this.depotCommandeCuisine = depotCommandeCuisine;
        this.journalDesEvenements = journalDesEvenements;
        this.depotPizza = depotPizza;
        this.serviceCommandes = serviceCommandes;


    }
    @Override
    public void commencerPreparationCommande(ReferenceCommandeCuisine kitchenOrderRef) {
        CommandeCuisine commandeCuisine = depotCommandeCuisine.findByRef(kitchenOrderRef);

    }

    @Override
    public void terminerPreparationPizza(ReferencePizza ref) {

    }

    @Override
    public void retirerPizzaDuFour(ReferencePizza ref) {

    }

    @Override
    public CommandeCuisine findKitchenOrderByOnlineOrderRef(ReferenceCommandeEnLigne onlineOrderRef) {
        return null;
    }

    @Override
    public CommandeCuisine findKitchenOrderByRef(ReferenceCommandeCuisine kitchenOrderRef) {
        return null;
    }

    @Override
    public Pizza findPizzaByRef(ReferencePizza ref) {
        return null;
    }

    @Override
    public Set<Pizza> findPizzasByKitchenOrderRef(ReferenceCommandeCuisine kitchenOrderRef) {
        return Set.of();
    }
}
