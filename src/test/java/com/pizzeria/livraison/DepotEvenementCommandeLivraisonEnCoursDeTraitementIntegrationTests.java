package com.pizzeria.livraison;

import com.pizzeria.infrastructure.evenements.adaptateurs.JounalDesEvenementsEnCours;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Matt Stine
 */
@DisplayName("The integrated in-process event-sourced delivery order repository")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class DepotEvenementCommandeLivraisonEnCoursDeTraitementIntegrationTests {

	private DepotCommandeLivraison repository;
	private JounalDesEvenementsEnCours eventLog;
	private CommandeLivraison commandeLivraison;
	private ReferenceCommandeCuisine kitchenOrderRef;

	@BeforeEach
	public void setUp() {
		eventLog = JounalDesEvenementsEnCours.instance();
		repository = new DepotEvenementCommandeLivraisonEnCoursDeTraitement(eventLog,
				new Theme("commandes-livraison"));
		ReferenceCommandeLivraison ref = repository.nextIdentity();
		kitchenOrderRef = new ReferenceCommandeCuisine();
		commandeLivraison = CommandeLivraison.builder()
				.ref(ref)
				.kitchenOrderRef(kitchenOrderRef)
				.onlineOrderRef(new ReferenceCommandeEnLigne())
				.pizza(CommandeLivraison.Pizza.builder().size(CommandeLivraison.Pizza.Size.MEDIUM).build())
				.journalDesEvenements(eventLog)
				.build();
	}

	@AfterEach
	public void tearDown() {
		this.eventLog.purgeSubscribers();
		this.eventLog.purgeEvents();
	}

	@Test
	@Tag("Lab7Tests")
	public void should_hydrate_a_delivery_order_when_found_by_its_kitchen_order_reference() {
		repository.add(commandeLivraison);

		assertThat(repository.findByKitchenOrderRef(kitchenOrderRef)).isEqualTo(commandeLivraison);
	}
}
