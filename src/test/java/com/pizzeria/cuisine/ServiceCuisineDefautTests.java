package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.ports.GestionnaireEvenements;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import com.pizzeria.commandes.ServiceCommandes;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@DisplayName("The default kitchen service")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class ServiceCuisineDefautTests {

	private ServiceCuisine service;
	private DepotCommandeCuisine depotCommandeCuisine;
	private JournalDesEvenements journalDesEvenements;

	@BeforeEach
	public void setUp() {
		journalDesEvenements = mock(JournalDesEvenements.class);
		depotCommandeCuisine = mock(DepotCommandeCuisine.class);
		DepotPizza depotPizza = mock(DepotPizza.class);
		ServiceCommandes serviceCommandes = mock(ServiceCommandes.class);
		service = new ServiceCuisineDefaut(journalDesEvenements, depotCommandeCuisine, depotPizza, serviceCommandes);
	}

	@Test
	@Tag("Lab6Tests")
	public void should_subscribe_to_the_ordering_topic() {
		verify(journalDesEvenements).souscrire(eq(new Theme("commandes")), isA(GestionnaireEvenements.class));
	}

	@Test
	@Tag("Lab6Tests")
	public void should_return_a_kitchen_order_by_its_online_order_reference() {
		ReferenceCommandeEnLigne onlineOrderRef = new ReferenceCommandeEnLigne();

		CommandeCuisine commandeCuisine = CommandeCuisine.builder()
				.journalDesEvenements(journalDesEvenements)
				.onlineOrderRef(onlineOrderRef)
				.ref(new ReferenceCommandeCuisine())
				.build();

		when(depotCommandeCuisine.rechercheParReferenceDeCommandeEnLigne(eq(onlineOrderRef))).thenReturn(commandeCuisine);

		assertThat(service.findKitchenOrderByOnlineOrderRef(onlineOrderRef)).isEqualTo(commandeCuisine);
	}

	@Test
	@Tag("Lab6Tests")
	public void should_subscribe_to_the_kitchen_orders_topic() {
		verify(journalDesEvenements).souscrire(eq(new Theme("commandes-cuisine")), isA(GestionnaireEvenements.class));
	}

	@Test
	@Tag("Lab6Tests")
	public void should_subscribe_to_the_pizzas_topic() {
		verify(journalDesEvenements).souscrire(eq(new Theme("pizzas")), isA(GestionnaireEvenements.class));
	}

}
