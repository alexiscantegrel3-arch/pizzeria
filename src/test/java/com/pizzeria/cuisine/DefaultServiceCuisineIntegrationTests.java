package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.events.adapters.InProcessEventLog;
import com.pizzeria.infrastructure.events.ports.Topic;
import com.pizzeria.commandes.OnlineOrder;
import com.pizzeria.commandes.OnlineOrderPaidEvent;
import com.pizzeria.commandes.OnlineOrderReference;
import com.pizzeria.commandes.OrderingService;
import org.junit.jupiter.api.*;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("The integrated default kitchen service")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class DefaultServiceCuisineIntegrationTests {

	private InProcessEventLog eventLog;
	private ServiceCuisine serviceCuisine;
	private OrderingService orderingService;
	private DepotCommandeCuisine depotCommandeCuisine;
	private DepotPizza depotPizza;
	private ReferenceCommandeCuisine kitchenOrderRef;
	private CommandeCuisine kitchenOrder;

	@BeforeEach
	public void setUp() {
		eventLog = InProcessEventLog.instance();
		depotCommandeCuisine = new InProcessEventSourcedKitchenOrderRepository(eventLog,
				new Topic("kitchen_orders"));
		depotPizza = new InProcessEventSourcedPizzaRepository(eventLog,
				new Topic("pizzas"));
		orderingService = mock(OrderingService.class);
		serviceCuisine = new DefaultServiceCuisine(eventLog, depotCommandeCuisine, depotPizza, orderingService);
		kitchenOrderRef = depotCommandeCuisine.nextIdentity();
		kitchenOrder = CommandeCuisine.builder()
				.ref(kitchenOrderRef)
				.onlineOrderRef(new OnlineOrderReference())
				.eventLog(eventLog)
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
		OnlineOrderReference ref = new OnlineOrderReference();
		OnlineOrderPaidEvent orderPaidEvent = new OnlineOrderPaidEvent(ref);

		OnlineOrder onlineOrder = OnlineOrder.builder()
				.type(OnlineOrder.Type.PICKUP)
				.eventLog(eventLog)
				.ref(ref)
				.build();

		onlineOrder.addPizza(com.pizzeria.commandes.Pizza.builder()
				.size(com.pizzeria.commandes.Pizza.Size.MEDIUM)
				.build());

		when(orderingService.findByRef(eq(ref))).thenReturn(onlineOrder);

		eventLog.publish(new Topic("ordering"), orderPaidEvent);

		CommandeCuisine commandeCuisine = serviceCuisine.findKitchenOrderByOnlineOrderRef(ref);
		assertThat(commandeCuisine).isNotNull();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_start_prepping_all_pizzas_when_it_receives_a_KitchenOrderPrepStartedEvent() {
		kitchenOrder.startPrep();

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
		kitchenOrder.startPrep();

		Set<Pizza> pizzasByKitchenOrderRef = serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef);

		Pizza pizza = pizzasByKitchenOrderRef.stream()
				.findFirst()
				.get();

		pizza.finishPrep();

		pizza = depotPizza.findByRef(pizza.getRef());
		assertThat(pizza.estEnCuisson()).isTrue();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_start_baking_the_order_when_it_receives_a_PizzaBakeStartedEvent() {
		kitchenOrder.startPrep();

		Set<Pizza> pizzasByKitchenOrderRef = serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef);

		pizzasByKitchenOrderRef.forEach(Pizza::finishPrep);

		kitchenOrder = depotCommandeCuisine.findByRef(kitchenOrderRef);
		assertThat(kitchenOrder.isBaking()).isTrue();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_start_assembling_the_order_when_it_receives_the_first_PizzaBakeFinishedEvent() {
		kitchenOrder.startPrep();

		// Load pizzas that are prepping...
		Set<Pizza> pizzasByKitchenOrderRef = serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef);
		pizzasByKitchenOrderRef.forEach(Pizza::finishPrep);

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
		serviceCuisine.startOrderPrep(kitchenOrderRef);
		kitchenOrder = serviceCuisine.findKitchenOrderByRef(kitchenOrderRef);
		assertThat(kitchenOrder.isPrepping()).isTrue();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_finish_prepping_the_pizza_when_it_receives_the_finish_pizza_prep_command() {
		kitchenOrder.startPrep();

		Pizza pizza = serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef).stream()
				.findFirst().get();

		ReferencePizza ref = pizza.getRef();
		serviceCuisine.finishPizzaPrep(ref);
		pizza = serviceCuisine.findPizzaByRef(ref);

		assertThat(pizza.estEnCuisson()).isTrue();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_remove_the_pizza_from_the_oven_when_it_receives_the_remove_pizza_from_oven_command() {
		kitchenOrder.startPrep();

		Pizza pizza = serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef).stream()
				.findFirst().get();

		pizza.finishPrep();

		serviceCuisine.removePizzaFromOven(pizza.getRef());

		pizza = serviceCuisine.findPizzaByRef(pizza.getRef());

		assertThat(pizza.estCuite()).isTrue();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_finish_assembling_the_order_when_it_recevies_the_final_PizzaBakeFinishedEvent() {
		kitchenOrder.startPrep();

		serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef)
				.forEach(Pizza::finishPrep);

		serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef)
				.forEach(pizza -> serviceCuisine.removePizzaFromOven(pizza.getRef()));

		kitchenOrder = serviceCuisine.findKitchenOrderByRef(kitchenOrderRef);

		assertThat(kitchenOrder.hasFinishedAssembly()).isTrue();
	}

	@Test
	@Tag("Lab6Tests")
	public void should_successfully_process_an_order_with_only_one_pizza() {
		kitchenOrderRef = depotCommandeCuisine.nextIdentity();

		kitchenOrder = CommandeCuisine.builder()
				.ref(kitchenOrderRef)
				.onlineOrderRef(new OnlineOrderReference())
				.eventLog(eventLog)
				.pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.MOYENNE).build())
				.build();
		depotCommandeCuisine.add(kitchenOrder);


		kitchenOrder.startPrep();

		serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef)
				.forEach(Pizza::finishPrep);

		serviceCuisine.findPizzasByKitchenOrderRef(kitchenOrderRef)
				.forEach(pizza -> serviceCuisine.removePizzaFromOven(pizza.getRef()));

		kitchenOrder = serviceCuisine.findKitchenOrderByRef(kitchenOrderRef);

		assertThat(kitchenOrder.hasFinishedAssembly()).isTrue();
	}

}
