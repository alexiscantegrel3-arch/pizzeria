package com.pizzeria.livraison;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.repository.ports.Agregat;
import com.pizzeria.infrastructure.repository.ports.EtatAgregat;
import com.pizzeria.infrastructure.repository.ports.Reference;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import lombok.Builder;
import lombok.NonNull;
import lombok.Singular;
import lombok.Value;

import java.util.List;
import java.util.function.BiFunction;

/**
 * @author Matt Stine
 */
@Value
public final class CommandeLivraison implements Agregat {

	@Builder
	private CommandeLivraison(@NonNull ReferenceCommandeLivraison ref,
							  @NonNull ReferenceCommandeCuisine kitchenOrderRef,
							  @NonNull ReferenceCommandeEnLigne onlineOrderRef,
							  @Singular List<Pizza> pizzas,
							  @NonNull JournalDesEvenements journalDesEvenements) {
		throw new IllegalStateException("Builder constructor must be implemented!");
	}

	/**
	 * Private no-args ctor to support reflection ONLY.
	 */
	@SuppressWarnings("unused")
	private CommandeLivraison() {
	}

	@Override
	public CommandeLivraison identite() {
		return null;
	}

	@Override
	public BiFunction<CommandeLivraison, EvenementCommandeLivraison, CommandeLivraison> fonctionAccumulateur() {
		return null;
	}

	@Override
	public Reference getRef() {
		return null;
	}

	@Override
	public OrderState etat() {
		return null;
	}

	boolean isReadyForDelivery() {
		return false;
	}

	enum State {
	}

	private static class Accumulator implements BiFunction<CommandeLivraison, EvenementCommandeLivraison, CommandeLivraison> {

		@Override
		public CommandeLivraison apply(CommandeLivraison commandeLivraison, EvenementCommandeLivraison evenementCommandeLivraison) {
			return null;
		}
	}

	/*
	 * Pizza Value Object for KitchenOrder Details Only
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
	}
}
