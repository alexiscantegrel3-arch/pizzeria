package com.pizzeria.cuisine;

import com.pizzeria.commandes.CommandeEnLigne;
import com.pizzeria.commandes.EvenementCommandeEnLignePayee;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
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

		journalDesEvenements.souscrire(new Theme("commandes"), (e) -> {
			if (e instanceof EvenementCommandeEnLignePayee) {
				EvenementCommandeEnLignePayee event = (EvenementCommandeEnLignePayee) e;
				CommandeEnLigne commandeEnLigne = serviceCommandes.findByRef(event.getRef());

				CommandeCuisine.CommandeCuisineBuilder builder = CommandeCuisine.builder()
						.ref(depotCommandeCuisine.nextIdentity())
						.onlineOrderRef(commandeEnLigne.getRef())
						.journalDesEvenements(journalDesEvenements);

				// Convertir chaque pizza de la commande en ligne
				for (com.pizzeria.commandes.Pizza pizza : commandeEnLigne.getPizzas()) {
					CommandeCuisine.Pizza.Taille taille = convertirTaille(pizza.getSize());
					builder.pizza(CommandeCuisine.Pizza.builder().taille(taille).build());
				}

				CommandeCuisine commandeCuisine = builder.build();
				depotCommandeCuisine.add(commandeCuisine);
			}
		});

		// Scénario 4 : Souscrire au thème "commandes-cuisine" pour créer les pizzas lors d'un EvenementCommandeCuisinePreparationCommencee
		journalDesEvenements.souscrire(new Theme("commandes-cuisine"), (e) -> {
			if (e instanceof EvenementCommandeCuisinePreparationCommencee) {
				EvenementCommandeCuisinePreparationCommencee event = (EvenementCommandeCuisinePreparationCommencee) e;
				CommandeCuisine commandeCuisine = depotCommandeCuisine.findByRef(event.getRef());

				for (CommandeCuisine.Pizza pizzaVO : commandeCuisine.getPizzas()) {
					Pizza pizza = Pizza.builder()
							.ref(depotPizza.nextIdentity())
							.referenceCommandeCuisine(commandeCuisine.getRef())
							.size(convertirTailleVersPizzaSize(pizzaVO.getTaille()))
							.journalDesEvenements(journalDesEvenements)
							.build();
					depotPizza.add(pizza);
					pizza.commencerPreparation();
				}
			}
		});

		journalDesEvenements.souscrire(new Theme("pizzas"), (e) -> {
			if (e instanceof EvenementPizzaDressageFinie) {
				// Scénario 6 : Commencer la cuisson de la pizza
				EvenementPizzaDressageFinie event = (EvenementPizzaDressageFinie) e;
				Pizza pizza = depotPizza.findByRef(event.getRef());
				pizza.commencerCuisson();

			} else if (e instanceof EvenementPizzaCuissonCommencee) {
				// Scénario 7 : Commencer la cuisson de la commande si elle est en préparation
				EvenementPizzaCuissonCommencee event = (EvenementPizzaCuissonCommencee) e;
				Pizza pizza = depotPizza.findByRef(event.getRef());
				CommandeCuisine commandeCuisine = depotCommandeCuisine.findByRef(pizza.getReferenceCommandeCuisine());
				if (commandeCuisine.estEnPreparation()) {
					commandeCuisine.commencerCuisson();
				}

			} else if (e instanceof EvenementPizzaCuissonFinie) {
				// Scénarios 9 et 10 : Gérer l'assemblage de la commande
				EvenementPizzaCuissonFinie event = (EvenementPizzaCuissonFinie) e;
				Pizza pizza = depotPizza.findByRef(event.getRef());
				CommandeCuisine commandeCuisine = depotCommandeCuisine.findByRef(pizza.getReferenceCommandeCuisine());

				// Scénario 9 : Commencer l'assemblage à la première pizza cuite
				if (commandeCuisine.estEnCuisson()) {
					commandeCuisine.commencerAssemblage();
				}

				// Scénario 10 : Terminer l'assemblage quand toutes les pizzas sont cuites
				Set<Pizza> toutesLesPizzas = depotPizza.rechercherParReferenceDeCommandeCuisine(commandeCuisine.getRef());
				boolean toutesLesPizzasSontCuites = toutesLesPizzas.stream().allMatch(Pizza::estCuite);
				if (toutesLesPizzasSontCuites && commandeCuisine.hasStartedAssembly()) {
					commandeCuisine.terminerAssemblage();
				}
			}
		});
	}

	// --- Commandes ---

	@Override
	public void commencerPreparationCommande(ReferenceCommandeCuisine kitchenOrderRef) {
		CommandeCuisine commandeCuisine = depotCommandeCuisine.findByRef(kitchenOrderRef);
		commandeCuisine.commencerPreparation();
	}

	@Override
	public void terminerPreparationPizza(ReferencePizza ref) {
		Pizza pizza = depotPizza.findByRef(ref);
		pizza.terminerPreparation();
	}

	@Override
	public void retirerPizzaDuFour(ReferencePizza ref) {
		Pizza pizza = depotPizza.findByRef(ref);
		pizza.terminerCuisson();
	}

	// --- Recherches ---

	@Override
	public CommandeCuisine findKitchenOrderByRef(ReferenceCommandeCuisine kitchenOrderRef) {
		return depotCommandeCuisine.findByRef(kitchenOrderRef);
	}

	@Override
	public CommandeCuisine findKitchenOrderByOnlineOrderRef(ReferenceCommandeEnLigne onlineOrderRef) {
		return depotCommandeCuisine.rechercheParReferenceDeCommandeEnLigne(onlineOrderRef);
	}

	@Override
	public Pizza findPizzaByRef(ReferencePizza ref) {
		return depotPizza.findByRef(ref);
	}

	@Override
	public Set<Pizza> findPizzasByKitchenOrderRef(ReferenceCommandeCuisine kitchenOrderRef) {
		return depotPizza.rechercherParReferenceDeCommandeCuisine(kitchenOrderRef);
	}

	// --- Helpers de conversion ---

	private CommandeCuisine.Pizza.Taille convertirTaille(com.pizzeria.commandes.Pizza.Size size) {
		switch (size) {
			case MEDIUM: return CommandeCuisine.Pizza.Taille.MOYENNE;
			default: return CommandeCuisine.Pizza.Taille.MOYENNE;
		}
	}

	private Pizza.Size convertirTailleVersPizzaSize(CommandeCuisine.Pizza.Taille taille) {
		switch (taille) {
			case PETITE: return Pizza.Size.PETITE;
			case GRANDE: return Pizza.Size.GRANDE;
			case MOYENNE: default: return Pizza.Size.MOYENNE;
		}
	}
}