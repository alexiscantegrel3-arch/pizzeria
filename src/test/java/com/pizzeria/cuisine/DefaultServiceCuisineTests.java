package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.events.ports.EventHandler;
import com.pizzeria.infrastructure.events.ports.EventLog;
import com.pizzeria.infrastructure.events.ports.Topic;
import com.pizzeria.commandes.OnlineOrderReference;
import com.pizzeria.commandes.OrderingService;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@DisplayName("The default kitchen service")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class DefaultServiceCuisineTests {

	private ServiceCuisine service;
	private DepotCommandeCuisine depotCommandeCuisine;
	private EventLog eventLog;

	@BeforeEach
	public void setUp() {
		eventLog = mock(EventLog.class);
		depotCommandeCuisine = mock(DepotCommandeCuisine.class);
		DepotPizza depotPizza = mock(DepotPizza.class);
		OrderingService orderingService = mock(OrderingService.class);
		service = new DefaultServiceCuisine(eventLog, depotCommandeCuisine, depotPizza, orderingService);
	}

	@Test
	@Tag("Lab6Tests")
	public void should_subscribe_to_the_ordering_topic() {
		verify(eventLog).subscribe(eq(new Topic("ordering")), isA(EventHandler.class));
	}

	@Test
	@Tag("Lab6Tests")
	public void should_return_a_kitchen_order_by_its_online_order_reference() {
		OnlineOrderReference onlineOrderRef = new OnlineOrderReference();

		CommandeCuisine commandeCuisine = CommandeCuisine.builder()
				.eventLog(eventLog)
				.onlineOrderRef(onlineOrderRef)
				.ref(new ReferenceCommandeCuisine())
				.build();

		when(depotCommandeCuisine.findByOnlineOrderRef(eq(onlineOrderRef))).thenReturn(commandeCuisine);

		assertThat(service.findKitchenOrderByOnlineOrderRef(onlineOrderRef)).isEqualTo(commandeCuisine);
	}

	@Test
	@Tag("Lab6Tests")
	public void should_subscribe_to_the_kitchen_orders_topic() {
		verify(eventLog).subscribe(eq(new Topic("kitchen_orders")), isA(EventHandler.class));
	}

	@Test
	@Tag("Lab6Tests")
	public void should_subscribe_to_the_pizzas_topic() {
		verify(eventLog).subscribe(eq(new Topic("pizzas")), isA(EventHandler.class));
	}

}
