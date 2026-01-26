package com.pizzeria.livraison;

import com.pizzeria.infrastructure.events.ports.EventLog;
import com.pizzeria.cuisine.ReferenceCommandeCuisine;
import com.pizzeria.commandes.OnlineOrderReference;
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

	private DeliveryOrder deliveryOrder;
	private DeliveryOrderReference ref;

	@BeforeEach
	public void setUp() {
		EventLog eventLog = mock(EventLog.class);
		ref = new DeliveryOrderReference();
		deliveryOrder = DeliveryOrder.builder()
				.ref(ref)
				.kitchenOrderRef(new ReferenceCommandeCuisine())
				.onlineOrderRef(new OnlineOrderReference())
				.pizza(DeliveryOrder.Pizza.builder().size(DeliveryOrder.Pizza.Size.MEDIUM).build())
				.eventLog(eventLog)
				.build();
	}

	@Test
	@Tag("Lab7Tests")
	public void should_be_buildable() {
		assertThat(deliveryOrder).isNotNull();
	}

	@Test
	@Tag("Lab7Tests")
	public void should_start_in_the_ready_for_delivery_state() {
		assertThat(deliveryOrder.isReadyForDelivery()).isTrue();
	}

	@Test
	@Tag("Lab7Tests")
	public void accumulator_function_should_return_an_added_delivery_order() {
		DeliveryOrderAddedEvent deliveryOrderAddedEvent = new DeliveryOrderAddedEvent(ref, deliveryOrder.etat());
		assertThat(deliveryOrder.accumulatorFunction().apply(deliveryOrder.identity(), deliveryOrderAddedEvent)).isEqualTo(deliveryOrder);
	}
}
