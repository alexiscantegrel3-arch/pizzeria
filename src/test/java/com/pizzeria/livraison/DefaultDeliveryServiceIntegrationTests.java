package com.pizzeria.livraison;

import com.pizzeria.infrastructure.events.adapters.InProcessEventLog;
import com.pizzeria.infrastructure.events.ports.Topic;
import com.pizzeria.cuisine.CommandeCuisine;
import com.pizzeria.cuisine.KitchenOrderAssemblyFinishedEvent;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;
import com.pizzeria.cuisine.ServiceCuisine;
import com.pizzeria.commandes.OnlineOrder;
import com.pizzeria.commandes.OnlineOrderReference;
import com.pizzeria.commandes.OrderingService;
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

	private InProcessEventLog eventLog;
	private DeliveryService deliveryService;
	private OrderingService orderingService;
	private ServiceCuisine serviceCuisine;

	@BeforeEach
	public void setUp() {
		eventLog = InProcessEventLog.instance();
		DeliveryOrderRepository deliveryOrderRepository = new InProcessEventSourcedDeliveryOrderRepository(eventLog,
				new Topic("delivery_orders"));
		orderingService = mock(OrderingService.class);
		serviceCuisine = mock(ServiceCuisine.class);
		deliveryService = new DeliveryService(eventLog, deliveryOrderRepository, orderingService, serviceCuisine);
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
		KitchenOrderAssemblyFinishedEvent kitchenOrderAssemblyFinishedEvent = new KitchenOrderAssemblyFinishedEvent(kitchenOrderRef);

		OnlineOrderReference onlineOrderRef = new OnlineOrderReference();
		OnlineOrder onlineOrder = OnlineOrder.builder()
				.type(OnlineOrder.Type.DELIVERY)
				.eventLog(eventLog)
				.ref(onlineOrderRef)
				.build();

		CommandeCuisine commandeCuisine = CommandeCuisine.builder()
				.ref(kitchenOrderRef)
				.onlineOrderRef(onlineOrderRef)
				.pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.MOYENNE).build())
				.pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.GRANDE).build())
				.eventLog(eventLog)
				.build();

		when(orderingService.findByRef(onlineOrderRef)).thenReturn(onlineOrder);
		when(serviceCuisine.findKitchenOrderByRef(kitchenOrderRef)).thenReturn(commandeCuisine);

		eventLog.publish(new Topic("kitchen_orders"), kitchenOrderAssemblyFinishedEvent);

		DeliveryOrder deliveryOrder = deliveryService.findDeliveryOrderByKitchenOrderRef(kitchenOrderRef);
		assertThat(deliveryOrder).isNotNull();
	}
}
