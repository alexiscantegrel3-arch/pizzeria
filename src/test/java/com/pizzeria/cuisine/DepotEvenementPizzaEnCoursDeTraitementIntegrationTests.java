package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.adaptateurs.JounalDesEvenementsEnCours;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Matt Stine
 */
@DisplayName("The integrated in-process event-sourced pizza repository")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class DepotEvenementPizzaEnCoursDeTraitementIntegrationTests {

	private DepotPizza repository;
	private JounalDesEvenementsEnCours journal;
	private Pizza pizza;
	private ReferenceCommandeCuisine kitchenOrderRef;

	@BeforeEach
	public void setUp() {
		journal = JounalDesEvenementsEnCours.instance();
		repository = new DepotEvenementPizzaEnCoursDeTraitement(journal,
				new Theme("pizzas"));
		ReferencePizza ref = repository.nextIdentity();
		kitchenOrderRef = new ReferenceCommandeCuisine();
		pizza = Pizza.builder()
				.ref(ref)
				.referenceCommandeCuisine(kitchenOrderRef)
				.journalDesEvenements(journal)
				.size(Pizza.Size.MOYENNE)
				.build();
	}

	@AfterEach
	public void tearDown() {
		this.journal.purgeSubscribers();
		this.journal.purgeEvents();
	}

	@Test
	@Tag("Lab5Tests")
	public void should_hydrate_a_pizza_when_found_by_its_kitchen_order_reference() {
		repository.add(pizza);

		assertThat(repository.rechercherParReferenceDeCommandeCuisine(kitchenOrderRef)).contains(pizza);
	}
}
