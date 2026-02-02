package com.pizzeria.livraison;

import com.pizzeria.infrastructure.evenements.ports.GestionnaireEvenements;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;
import com.pizzeria.cuisine.ServiceCuisine;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import com.pizzeria.commandes.ServiceCommandes;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.*;

/**
 * @author Matt Stine
 */
@DisplayName("The default delivery service")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class DefaultDeliveryServiceTests {

	private ServiceLivraison service;
	private JournalDesEvenements journalDesEvenements;
	private DepotCommandeLivraison depotCommandeLivraison;

	@BeforeEach
	public void setUp() {
		journalDesEvenements = mock(JournalDesEvenements.class);
		depotCommandeLivraison = mock(DepotCommandeLivraison.class);
		ServiceCommandes serviceCommandes = mock(ServiceCommandes.class);
		ServiceCuisine serviceCuisine = mock(ServiceCuisine.class);
		service = new ServiceLivraison(journalDesEvenements, depotCommandeLivraison, serviceCommandes, serviceCuisine);
	}

	@Test
	@Tag("Lab7Tests")
	public void should_subscribe_to_the_kitchen_orders_topic() {
		verify(journalDesEvenements).souscrire(eq(new Theme("commandes-cuisine")), isA(GestionnaireEvenements.class));
	}

	@Test
	@Tag("Lab7Tests")
	public void should_return_a_delivery_order_by_its_kitchen_order_reference() {
		ReferenceCommandeCuisine kitchenOrderRef = new ReferenceCommandeCuisine();

		CommandeLivraison commandeLivraison = CommandeLivraison.builder()
				.ref(new ReferenceCommandeLivraison())
				.kitchenOrderRef(new ReferenceCommandeCuisine())
				.onlineOrderRef(new ReferenceCommandeEnLigne())
				.pizza(CommandeLivraison.Pizza.builder().size(CommandeLivraison.Pizza.Size.MEDIUM).build())
				.journalDesEvenements(journalDesEvenements)
				.build();

		when(depotCommandeLivraison.findByKitchenOrderRef(eq(kitchenOrderRef))).thenReturn(commandeLivraison);

		assertThat(service.findDeliveryOrderByKitchenOrderRef(kitchenOrderRef)).isEqualTo(commandeLivraison);
	}
}
