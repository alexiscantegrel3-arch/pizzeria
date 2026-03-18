package com.pizzeria.livraison;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.repository.ports.Agregat;
import com.pizzeria.infrastructure.repository.ports.EtatAgregat;
import com.pizzeria.infrastructure.repository.ports.Reference;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import lombok.*;
import lombok.experimental.NonFinal;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.List;
import java.util.function.BiFunction;

/**
 * @author Matt Stine
 */
@Value
@EqualsAndHashCode(of = {"ref", "kitchenOrderRef", "onlineOrderRef", "pizzas", "etat"})
@AggregateRoot
public final class CommandeLivraison implements Agregat {

	@Identity
	ReferenceCommandeLivraison ref;
	ReferenceCommandeCuisine kitchenOrderRef;
	ReferenceCommandeEnLigne onlineOrderRef;
	List<Pizza> pizzas;
	JournalDesEvenements journalDesEvenements;
	@NonFinal
	State etat;

	@Builder
	private CommandeLivraison(@NonNull ReferenceCommandeLivraison ref,
							  @NonNull ReferenceCommandeCuisine kitchenOrderRef,
							  @NonNull ReferenceCommandeEnLigne onlineOrderRef,
							  @Singular List<Pizza> pizzas,
							  @NonNull JournalDesEvenements journalDesEvenements) {
		this.ref = ref;
		this.kitchenOrderRef = kitchenOrderRef;
		this.onlineOrderRef = onlineOrderRef;
		this.pizzas = pizzas;
		this.journalDesEvenements = journalDesEvenements;
		this.etat = State.PRET_POUR_LIVRAISON;
	}

	/**
	 * Private no-args ctor to support reflection ONLY.
	 */
	@SuppressWarnings("unused")
	private CommandeLivraison() {
		this.ref = null;
		this.kitchenOrderRef = null;
		this.onlineOrderRef = null;
		this.pizzas = null;
		this.journalDesEvenements = null;
	}

	@Override
	public CommandeLivraison identite() {
		return CommandeLivraison.builder()
				.ref(ReferenceCommandeLivraison.IDENTITE)
				.kitchenOrderRef(ReferenceCommandeCuisine.IDENTITY)
				.onlineOrderRef(new ReferenceCommandeEnLigne(""))
				.journalDesEvenements(JournalDesEvenements.IDENTITY)
				.build();
	}

	@Override
	public BiFunction<CommandeLivraison, EvenementCommandeLivraison, CommandeLivraison> fonctionAccumulateur() {
		return new Accumulateur();
	}

	@Override
	public ReferenceCommandeLivraison getRef() {
		return ref;
	}

	@Override
	public OrderState etat() {
		return new OrderState(ref, kitchenOrderRef, onlineOrderRef, pizzas);
	}

	boolean isReadyForDelivery() {
		return this.etat == State.PRET_POUR_LIVRAISON;
	}

	enum State {
		PRET_POUR_LIVRAISON
	}

	private static class Accumulateur implements BiFunction<CommandeLivraison, EvenementCommandeLivraison, CommandeLivraison> {

		@Override
		public CommandeLivraison apply(CommandeLivraison commandeLivraison, EvenementCommandeLivraison evenementCommandeLivraison) {
			if (evenementCommandeLivraison instanceof EvenementCommandeLivraisonAjoutee) {
				EvenementCommandeLivraisonAjoutee event = (EvenementCommandeLivraisonAjoutee) evenementCommandeLivraison;
				OrderState state = event.getState();

				CommandeLivraison nouvelle = CommandeLivraison.builder()
						.ref(state.getRef())
						.kitchenOrderRef(state.getKitchenOrderRef())
						.onlineOrderRef(state.getOnlineOrderRef())
						.pizzas(state.getPizzas())
						.journalDesEvenements(commandeLivraison.journalDesEvenements)
						.build();
				nouvelle.etat = State.PRET_POUR_LIVRAISON;
				return nouvelle;
			}
			throw new IllegalStateException("Événement inconnu");
		}
	}

	/*
	 * Pizza Value Object for DeliveryOrder Details Only
	 */
	@Value
	public static final class Pizza {
		Size size;

		@Builder
		private Pizza(@NonNull Size size) {
			this.size = size;
		}

		public enum Size {
			SMALL, MEDIUM, LARGE
		}
	}

	@Value
	static class OrderState implements EtatAgregat {
		ReferenceCommandeLivraison ref;
		ReferenceCommandeCuisine kitchenOrderRef;
		ReferenceCommandeEnLigne onlineOrderRef;
		List<Pizza> pizzas;
	}
}