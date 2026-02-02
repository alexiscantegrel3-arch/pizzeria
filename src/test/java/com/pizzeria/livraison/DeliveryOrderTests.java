package com.pizzeria.livraison;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * @author Matt Stine
 */
@DisplayName("A delivery order")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class DeliveryOrderTests {

	private CommandeLivraison commandeLivraison;
	private ReferenceCommandeLivraison ref;

	@BeforeEach
	public void setUp() {
		JournalDesEvenements journalDesEvenements = mock(JournalDesEvenements.class);
		ref = new ReferenceCommandeLivraison();
		commandeLivraison = CommandeLivraison.builder()
				.ref(ref)
				.kitchenOrderRef(new ReferenceCommandeCuisine())
				.onlineOrderRef(new ReferenceCommandeEnLigne())
				.pizza(CommandeLivraison.Pizza.builder().size(CommandeLivraison.Pizza.Size.MEDIUM).build())
				.journalDesEvenements(journalDesEvenements)
				.build();
	}

	@Test
	@Tag("Lab7Tests")
	public void should_be_buildable() {
		assertThat(commandeLivraison).isNotNull();
	}

	@Test
	@Tag("Lab7Tests")
	public void should_start_in_the_ready_for_delivery_state() {
		assertThat(commandeLivraison.isReadyForDelivery()).isTrue();
	}

	@Test
	@Tag("Lab7Tests")
	public void accumulator_function_should_return_an_added_delivery_order() {
		EvenementCommandeLivraisonAjoutee evenementCommandeLivraisonAjoutee = new EvenementCommandeLivraisonAjoutee(ref, commandeLivraison.etat());
		assertThat(commandeLivraison.fonctionAccumulateur().apply(commandeLivraison.identite(), evenementCommandeLivraisonAjoutee)).isEqualTo(commandeLivraison);
	}
}
