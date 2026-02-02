package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.adaptateurs.JounalDesEvenementsEnCours;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.commandes.CommandeEnLigne;
import com.pizzeria.commandes.EvenementCommandeEnLignePayee;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import com.pizzeria.commandes.ServiceCommandes;
import org.junit.jupiter.api.*;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("The integrated default kitchen service")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class ServiceCuisineDefautIntegrationTests {

	private JounalDesEvenementsEnCours eventLog;
	private ServiceCuisine serviceCuisine;
	private ServiceCommandes serviceCommandes;
	private DepotCommandeCuisine depotCommandeCuisine;
	private DepotPizza depotPizza;
	private ReferenceCommandeCuisine kitchenOrderRef;
	private CommandeCuisine kitchenOrder;

	@BeforeEach
	public void setUp() {
		eventLog = JounalDesEvenementsEnCours.instance();
		depotCommandeCuisine = new DepotEvenementsCommandeCuisineEnCoursDeTraitement(eventLog,
				new Theme("commandes-cuisine"));
		depotPizza = new DepotEvenementPizzaEnCoursDeTraitement(eventLog,
				new Theme("pizzas"));
		serviceCommandes = mock(ServiceCommandes.class);
		serviceCuisine = new ServiceCuisineDefaut(eventLog, depotCommandeCuisine, depotPizza, serviceCommandes);
		kitchenOrderRef = depotCommandeCuisine.nextIdentity();
		kitchenOrder = CommandeCuisine.builder()
				.ref(kitchenOrderRef)
				.onlineOrderRef(new ReferenceCommandeEnLigne())
				.journalDesEvenements(eventLog)
				.pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.MOYENNE).build())
				.pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.GRANDE).build())
				.build();
		depotCommandeCuisine.add(kitchenOrder);
	}

	@AfterEach
	public void tearDown() {
		this.eventLog.purgeSubscribers();
		this.eventLog.purgeEvents();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_add_a_kitchen_order_to_the_queue_when_it_receives_an_OnlineOrderPaidEvent() {
		ReferenceCommandeEnLigne ref = new ReferenceCommandeEnLigne();
		EvenementCommandeEnLignePayee orderPaidEvent = new EvenementCommandeEnLignePayee(ref);

		CommandeEnLigne commandeEnLigne = CommandeEnLigne.builder()
				.type(CommandeEnLigne.Type.RETRAIT)
				.journalDesEvenements(eventLog)
				.ref(ref)
				.build();

		commandeEnLigne.addPizza(com.pizzeria.commandes.Pizza.builder()
				.size(com.pizzeria.commandes.Pizza.Size.MEDIUM)
				.build());

		when(serviceCommandes.findByRef(eq(ref))).thenReturn(commandeEnLigne);

		eventLog.publier(new Theme("commandes"), orderPaidEvent);

		CommandeCuisine commandeCuisine = serviceCuisine.findKitchenOrderByOnlineOrderRef(ref);
		assertThat(commandeCuisine).isNotNull();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_start_prepping_all_pizzas_when_it_receives_a_KitchenOrderPrepStartedEvent() {
		kitchenOrder.commencerPreparation();

		Set<Pizza> pizzas = serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef);

		assertThat(pizzas.size()).isEqualTo(2);

		assertThat(pizzas.stream()
				.filter(pizza -> pizza.getSize() == Pizza.Size.MOYENNE)
				.count()).isEqualTo(1);

		assertThat(pizzas.stream()
				.filter(pizza -> pizza.getSize() == Pizza.Size.GRANDE)
				.count()).isEqualTo(1);

		assertThat(pizzas.stream()
				.filter(pizza -> pizza.getEtat() == Pizza.Etat.EN_PREPARATION)
				.count()).isEqualTo(2);
	}

	@Test
	@Tag("Lab6Tests")
	public void should_start_baking_the_pizza_when_it_receives_a_PizzaPrepFinishedEvent() {
		kitchenOrder.commencerPreparation();

		Set<Pizza> pizzasByKitchenOrderRef = serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef);

		Pizza pizza = pizzasByKitchenOrderRef.stream()
				.findFirst()
				.get();

		pizza.terminerPreparation();

		pizza = depotPizza.findByRef(pizza.getRef());
		assertThat(pizza.estEnCuisson()).isTrue();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_start_baking_the_order_when_it_receives_a_PizzaBakeStartedEvent() {
		kitchenOrder.commencerPreparation();

		Set<Pizza> pizzasByKitchenOrderRef = serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef);

		pizzasByKitchenOrderRef.forEach(Pizza::terminerPreparation);

		kitchenOrder = depotCommandeCuisine.findByRef(kitchenOrderRef);
		assertThat(kitchenOrder.estEnCuisson()).isTrue();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_start_assembling_the_order_when_it_receives_the_first_PizzaBakeFinishedEvent() {
		kitchenOrder.commencerPreparation();

		// Load pizzas that are prepping...
		Set<Pizza> pizzasByKitchenOrderRef = serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef);
		pizzasByKitchenOrderRef.forEach(Pizza::terminerPreparation);

		// Load pizzas that are baking...
		pizzasByKitchenOrderRef = serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef);
		pizzasByKitchenOrderRef.stream()
				.findFirst()
				.ifPresent(Pizza::terminerCuisson);

		// Ensure order has started assembly...
		kitchenOrder = depotCommandeCuisine.findByRef(kitchenOrderRef);
		assertThat(kitchenOrder.hasStartedAssembly()).isTrue();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_start_prepping_the_kitchen_order_when_it_receives_the_start_order_prep_command() {
		serviceCuisine.commencerPreparationCommande(kitchenOrderRef);
		kitchenOrder = serviceCuisine.findKitchenOrderByRef(kitchenOrderRef);
		assertThat(kitchenOrder.estEnPreparation()).isTrue();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_finish_prepping_the_pizza_when_it_receives_the_finish_pizza_prep_command() {
		kitchenOrder.commencerPreparation();

		Pizza pizza = serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef).stream()
				.findFirst().get();

		ReferencePizza ref = pizza.getRef();
		serviceCuisine.terminerPreparationPizza(ref);
		pizza = serviceCuisine.findPizzaByRef(ref);

		assertThat(pizza.estEnCuisson()).isTrue();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_remove_the_pizza_from_the_oven_when_it_receives_the_remove_pizza_from_oven_command() {
		kitchenOrder.commencerPreparation();

		Pizza pizza = serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef).stream()
				.findFirst().get();

		pizza.terminerPreparation();

		serviceCuisine.retirerPizzaDuFour(pizza.getRef());

		pizza = serviceCuisine.findPizzaByRef(pizza.getRef());

		assertThat(pizza.estCuite()).isTrue();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_finish_assembling_the_order_when_it_recevies_the_final_PizzaBakeFinishedEvent() {
		kitchenOrder.commencerPreparation();

		serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef)
				.forEach(Pizza::terminerPreparation);

		serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef)
				.forEach(pizza -> serviceCuisine.retirerPizzaDuFour(pizza.getRef()));

		kitchenOrder = serviceCuisine.findKitchenOrderByRef(kitchenOrderRef);

		assertThat(kitchenOrder.aTermineAssemblage()).isTrue();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_successfully_process_an_order_with_only_one_pizza() {
		kitchenOrderRef = depotCommandeCuisine.nextIdentity();

		kitchenOrder = CommandeCuisine.builder()
				.ref(kitchenOrderRef)
				.onlineOrderRef(new ReferenceCommandeEnLigne())
				.journalDesEvenements(eventLog)
				.pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.MOYENNE).build())
				.build();
		depotCommandeCuisine.add(kitchenOrder);


		kitchenOrder.commencerPreparation();

		serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef)
				.forEach(Pizza::terminerPreparation);

		serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef)
				.forEach(pizza -> serviceCuisine.retirerPizzaDuFour(pizza.getRef()));

		kitchenOrder = serviceCuisine.findKitchenOrderByRef(kitchenOrderRef);

		assertThat(kitchenOrder.aTermineAssemblage()).isTrue();
	}

}
