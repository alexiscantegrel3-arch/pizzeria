package com.pizzeria.livraison;

import com.pizzeria.infrastructure.evenements.adaptateurs.JounalDesEvenementsEnCours;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.cuisine.CommandeCuisine;
import com.pizzeria.cuisine.EvenementCommandeCuisineAssemblageFini;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;
import com.pizzeria.cuisine.ServiceCuisine;
import com.pizzeria.commandes.CommandeEnLigne;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import com.pizzeria.commandes.ServiceCommandes;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Matt Stine
 */
@DisplayName("The integrated default delivery service")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class DefaultDeliveryServiceIntegrationTests {

	private JounalDesEvenementsEnCours eventLog;
	private ServiceLivraison serviceLivraison;
	private ServiceCommandes serviceCommandes;
	private ServiceCuisine serviceCuisine;

	@BeforeEach
	public void setUp() {
		eventLog = JounalDesEvenementsEnCours.instance();
		DepotCommandeLivraison depotCommandeLivraison = new DepotEvenementCommandeLivraisonEnCoursDeTraitement(eventLog,
				new Theme("commandes-livraison"));
		serviceCommandes = mock(ServiceCommandes.class);
		serviceCuisine = mock(ServiceCuisine.class);
		serviceLivraison = new ServiceLivraison(eventLog, depotCommandeLivraison, serviceCommandes, serviceCuisine);
	}

	@AfterEach
	public void tearDown() {
		this.eventLog.purgeSubscribers();
		this.eventLog.purgeEvents();
	}

	@Test
	@Tag("Lab7Tests")
	public void should_add_a_delivery_order_to_the_queue_when_it_receives_KitchenOrderAssemblyFinishedEvent() {
		ReferenceCommandeCuisine kitchenOrderRef = new ReferenceCommandeCuisine();
		EvenementCommandeCuisineAssemblageFini evenementCommandeCuisineAssemblageFini = new EvenementCommandeCuisineAssemblageFini(kitchenOrderRef);

		ReferenceCommandeEnLigne onlineOrderRef = new ReferenceCommandeEnLigne();
		CommandeEnLigne commandeEnLigne = CommandeEnLigne.builder()
				.type(CommandeEnLigne.Type.LIVRAISON)
				.journalDesEvenements(eventLog)
				.ref(onlineOrderRef)
				.build();

		CommandeCuisine commandeCuisine = CommandeCuisine.builder()
				.ref(kitchenOrderRef)
				.onlineOrderRef(onlineOrderRef)
				.pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.MOYENNE).build())
				.pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.GRANDE).build())
				.journalDesEvenements(eventLog)
				.build();

		when(serviceCommandes.findByRef(onlineOrderRef)).thenReturn(commandeEnLigne);
		when(serviceCuisine.findKitchenOrderByRef(kitchenOrderRef)).thenReturn(commandeCuisine);

		eventLog.publier(new Theme("commandes-cuisine"), evenementCommandeCuisineAssemblageFini);

		CommandeLivraison commandeLivraison = serviceLivraison.findDeliveryOrderByKitchenOrderRef(kitchenOrderRef);
		assertThat(commandeLivraison).isNotNull();
	}
}
