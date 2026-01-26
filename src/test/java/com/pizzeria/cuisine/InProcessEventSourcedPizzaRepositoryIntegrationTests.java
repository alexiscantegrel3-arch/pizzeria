package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.events.adapters.InProcessEventLog;
import com.pizzeria.infrastructure.events.ports.Topic;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Matt Stine
 */
@DisplayName("The integrated in-process event-sourced pizza repository")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class InProcessEventSourcedPizzaRepositoryIntegrationTests {

	private DepotPizza repository;
	private InProcessEventLog eventLog;
	private Pizza pizza;
	private ReferenceCommandeCuisine kitchenOrderRef;

	@BeforeEach
	public void setUp() {
		eventLog = InProcessEventLog.instance();
		repository = new InProcessEventSourcedPizzaRepository(eventLog,
				new Topic("pizzas"));
		ReferencePizza ref = repository.nextIdentity();
		kitchenOrderRef = new ReferenceCommandeCuisine();
		pizza = Pizza.builder()
				.ref(ref)
				.kitchenOrderRef(kitchenOrderRef)
				.eventLog(eventLog)
				.size(Pizza.Size.MOYENNE)
				.build();
	}

	@AfterEach
	public void tearDown() {
		this.eventLog.purgeSubscribers();
		this.eventLog.purgeEvents();
	}

	@Test
	@Tag("Lab5Tests")
	public void should_hydrate_a_pizza_when_found_by_its_kitchen_order_reference() {
		repository.add(pizza);

		assertThat(repository.findPizzasByKitchenOrderRef(kitchenOrderRef)).contains(pizza);
	}
}
