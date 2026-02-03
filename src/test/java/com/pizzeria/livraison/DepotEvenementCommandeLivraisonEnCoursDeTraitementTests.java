package com.pizzeria.livraison;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import org.junit.jupiter.api.*;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * @author Matt Stine
 */
@DisplayName("The in-process event-sourced delivery order repository")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class DepotEvenementCommandeLivraisonEnCoursDeTraitementTests {

	private DepotCommandeLivraison repository;
	private JournalDesEvenements journalDesEvenements;
	private ReferenceCommandeLivraison ref;
	private CommandeLivraison commandeLivraison;

	@BeforeEach
	public void setUp() {
		journalDesEvenements = mock(JournalDesEvenements.class);
		repository = new DepotEvenementCommandeLivraisonEnCoursDeTraitement(journalDesEvenements,
				new Theme("commandes-livraison"));
		ref = repository.nextIdentity();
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
	public void should_provide_the_next_available_identity() {
		assertThat(ref.getReference()).isNotNull();
	}

	@Test
	@Tag("Lab7Tests")
	public void should_publish_an_event_when_a_delivery_order_is_added() {
		repository.add(commandeLivraison);
		EvenementCommandeLivraisonAjoutee event = new EvenementCommandeLivraisonAjoutee(ref, commandeLivraison.etat());
		verify(journalDesEvenements).publier(eq(new Theme("commandes-livraison")), eq(event));
	}

	@Test
	@Tag("Lab7Tests")
	public void should_hydrate_a_delivery_order_when_it_is_found_by_its_reference() {
		repository.add(commandeLivraison);

		when(journalDesEvenements.eventsBy(new Theme("commandes-livraison")))
				.thenReturn(Collections.singletonList(new EvenementCommandeLivraisonAjoutee(ref, commandeLivraison.etat())));

		assertThat(repository.findByRef(ref)).isEqualTo(commandeLivraison);
	}
}
