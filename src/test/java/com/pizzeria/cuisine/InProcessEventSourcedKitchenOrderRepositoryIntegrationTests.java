package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.events.adapters.InProcessEventLog;
import com.pizzeria.infrastructure.events.ports.Topic;
import com.pizzeria.commandes.OnlineOrderReference;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("The integrated in-process event-sourced kitchen order repository")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class InProcessEventSourcedKitchenOrderRepositoryIntegrationTests {

    private DepotCommandeCuisine repository;
    private InProcessEventLog eventLog;
    private CommandeCuisine kitchenOrder;
    private OnlineOrderReference onlineOrderRef;

    @BeforeEach
    public void setUp() {
        eventLog = InProcessEventLog.instance();
        repository = new InProcessEventSourcedKitchenOrderRepository(eventLog,
                new Topic("kitchen_orders"));
        ReferenceCommandeCuisine ref = repository.nextIdentity();
        onlineOrderRef = new OnlineOrderReference();
        kitchenOrder = CommandeCuisine.builder()
                .ref(ref)
                .onlineOrderRef(onlineOrderRef)
                .pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.MOYENNE).build())
                .eventLog(eventLog)
                .build();
    }

    @AfterEach
    public void tearDown() {
        this.eventLog.purgeSubscribers();
        this.eventLog.purgeEvents();
    }

    @Test
    @Tag("Lab5Tests")
    public void should_hydrate_a_kitchen_order_when_found_by_its_online_order_reference() {
        repository.add(kitchenOrder);

        assertThat(repository.findByOnlineOrderRef(onlineOrderRef)).isEqualTo(kitchenOrder);
    }

}
