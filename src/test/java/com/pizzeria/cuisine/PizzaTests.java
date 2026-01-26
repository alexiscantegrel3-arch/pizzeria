package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.events.ports.EventLog;
import com.pizzeria.infrastructure.events.ports.Topic;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DisplayName("A pizza")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class PizzaTests {

    private Pizza pizza;
    private EventLog eventLog;
    private ReferencePizza ref;
    private ReferenceCommandeCuisine kitchenOrderRef;

    @BeforeEach
    public void setUp() {
        eventLog = mock(EventLog.class);
        ref = new ReferencePizza();
        kitchenOrderRef = new ReferenceCommandeCuisine();
        pizza = Pizza.builder()
                .ref(ref)
                .eventLog(eventLog)
                .kitchenOrderRef(kitchenOrderRef)
                .size(Pizza.Size.MOYENNE)
                .build();
    }

    @Test
	@Tag("Lab1Tests")
    public void should_be_buildable() {
        assertThat(pizza).isNotNull();
    }

    @Test
	@Tag("Lab1Tests")
    public void should_start_in_the_new_state() {
        assertThat(pizza.isNew()).isTrue();
    }

    @Test
	@Tag("Lab1Tests")
    public void should_update_its_state_when_it_starts_prepping() {
        pizza.startPrep();
        assertThat(pizza.estEnPreparation()).isTrue();
    }

    @Test
	@Tag("Lab1Tests")
    public void should_only_start_prepping_if_it_is_in_the_new_state() {
        pizza.startPrep();
        assertThatIllegalStateException().isThrownBy(pizza::startPrep);
    }

    @Test
	@Tag("Lab1Tests")
    public void should_update_its_state_when_it_finishes_prepping() {
        pizza.startPrep();
        pizza.finishPrep();
        assertThat(pizza.hasFinishedPrep()).isTrue();
    }

    @Test
	@Tag("Lab1Tests")
    public void should_only_finish_prepping_if_it_is_currently_prepping() {
        assertThatIllegalStateException().isThrownBy(pizza::finishPrep);
    }

    @Test
	@Tag("Lab1Tests")
    public void should_update_its_state_when_it_starts_baking() {
        pizza.startPrep();
        pizza.finishPrep();
        pizza.commencerCuisson();
        assertThat(pizza.estEnCuisson()).isTrue();
    }

    @Test
	@Tag("Lab1Tests")
    public void should_only_start_baking_if_it_is_prepped() {
        assertThatIllegalStateException().isThrownBy(pizza::commencerCuisson);
    }

    @SuppressWarnings("Duplicates")
    @Test
	@Tag("Lab1Tests")
    public void should_update_its_state_when_it_finishes_baking() {
        pizza.startPrep();
        pizza.finishPrep();
        pizza.commencerCuisson();
        pizza.terminerCuisson();
        assertThat(pizza.estCuite()).isTrue();
    }

    @Test
	@Tag("Lab1Tests")
    public void should_only_finish_baking_if_it_is_currently_baking() {
        assertThatIllegalStateException().isThrownBy(pizza::terminerCuisson);
    }

    @Test
	@Tag("Lab2Tests")
    public void should_publish_an_event_event_when_it_starts_prepping() {
        pizza.startPrep();
        verify(eventLog).publish(eq(new Topic("pizzas")), isA(EvenementPizzaDressageCommencee.class));
    }

    @Test
	@Tag("Lab2Tests")
    public void should_publish_an_event_when_it_finishes_prepping() {
        pizza.startPrep();
        pizza.finishPrep();

        verify(eventLog).publish(eq(new Topic("pizzas")), isA(EvenementPizzaDressageCommencee.class));
        verify(eventLog).publish(eq(new Topic("pizzas")), isA(EvenementPizzaDressageFinie.class));
    }

    @Test
	@Tag("Lab2Tests")
    public void should_publish_an_event_when_it_starts_baking() {
        pizza.startPrep();
        pizza.finishPrep();
        pizza.commencerCuisson();

        verify(eventLog).publish(eq(new Topic("pizzas")), isA(EvenementPizzaDressageCommencee.class));
        verify(eventLog).publish(eq(new Topic("pizzas")), isA(EvenementPizzaDressageFinie.class));
        verify(eventLog).publish(eq(new Topic("pizzas")), isA(EvenementPizzaCuissonCommencee.class));
    }

    @Test
	@Tag("Lab2Tests")
    public void should_publish_an_event_when_it_finishes_baking() {
        pizza.startPrep();
        pizza.finishPrep();
        pizza.commencerCuisson();
        pizza.terminerCuisson();

        verify(eventLog).publish(eq(new Topic("pizzas")), isA(EvenementPizzaDressageCommencee.class));
        verify(eventLog).publish(eq(new Topic("pizzas")), isA(EvenementPizzaDressageFinie.class));
        verify(eventLog).publish(eq(new Topic("pizzas")), isA(EvenementPizzaCuissonCommencee.class));
        verify(eventLog).publish(eq(new Topic("pizzas")), isA(EvenementPizzaCuissonFinie.class));
    }

    @Test
	@Tag("Lab4Tests")
    public void accumulator_function_should_return_an_added_pizza() {
        EvenementPizzaAjoutee pizzaAddedEvent = new EvenementPizzaAjoutee(ref, pizza.etat());
        assertThat(pizza.accumulatorFunction().apply(pizza.identity(), pizzaAddedEvent)).isEqualTo(pizza);
    }

    @Test
	@Tag("Lab4Tests")
    public void accumulator_function_should_return_a_prepping_pizza() {
        Pizza expectedPizza = Pizza.builder()
                .ref(ref)
                .eventLog(eventLog)
                .kitchenOrderRef(kitchenOrderRef)
                .size(Pizza.Size.MOYENNE)
                .build();
        expectedPizza.startPrep();

        EvenementPizzaAjoutee pizzaAddedEvent = new EvenementPizzaAjoutee(ref, pizza.etat());
        pizza.accumulatorFunction().apply(pizza.identity(), pizzaAddedEvent);

        EvenementPizzaDressageCommencee pizzaPrepStartedEvent = new EvenementPizzaDressageCommencee(ref);
        assertThat(pizza.accumulatorFunction().apply(pizza, pizzaPrepStartedEvent)).isEqualTo(expectedPizza);
    }

    @Test
	@Tag("Lab4Tests")
    public void accumulator_function_should_return_a_prepped_pizza() {
        Pizza expectedPizza = Pizza.builder()
                .ref(ref)
                .eventLog(eventLog)
                .kitchenOrderRef(kitchenOrderRef)
                .size(Pizza.Size.MOYENNE)
                .build();
        expectedPizza.startPrep();
        expectedPizza.finishPrep();

        EvenementPizzaAjoutee pizzaAddedEvent = new EvenementPizzaAjoutee(ref, pizza.etat());
        pizza.accumulatorFunction().apply(pizza.identity(), pizzaAddedEvent);

        EvenementPizzaDressageCommencee pizzaPrepStartedEvent = new EvenementPizzaDressageCommencee(ref);
        pizza.accumulatorFunction().apply(pizza, pizzaPrepStartedEvent);

        EvenementPizzaDressageFinie pizzaPrepFinishedEvent = new EvenementPizzaDressageFinie(ref);
        assertThat(pizza.accumulatorFunction().apply(pizza, pizzaPrepFinishedEvent)).isEqualTo(expectedPizza);
    }

    @Test
	@Tag("Lab4Tests")
    public void accumulator_function_should_return_a_baking_pizza() {
        Pizza expectedPizza = Pizza.builder()
                .ref(ref)
                .eventLog(eventLog)
                .kitchenOrderRef(kitchenOrderRef)
                .size(Pizza.Size.MOYENNE)
                .build();
        expectedPizza.startPrep();
        expectedPizza.finishPrep();
        expectedPizza.commencerCuisson();

        EvenementPizzaAjoutee pizzaAddedEvent = new EvenementPizzaAjoutee(ref, pizza.etat());
        pizza.accumulatorFunction().apply(pizza.identity(), pizzaAddedEvent);

        EvenementPizzaDressageCommencee pizzaPrepStartedEvent = new EvenementPizzaDressageCommencee(ref);
        pizza.accumulatorFunction().apply(pizza, pizzaPrepStartedEvent);

        EvenementPizzaDressageFinie pizzaPrepFinishedEvent = new EvenementPizzaDressageFinie(ref);
        pizza.accumulatorFunction().apply(pizza, pizzaPrepFinishedEvent);

        EvenementPizzaCuissonCommencee pizzaBakeStartedEvent = new EvenementPizzaCuissonCommencee(ref);
        assertThat(pizza.accumulatorFunction().apply(pizza, pizzaBakeStartedEvent)).isEqualTo(expectedPizza);
    }

    @Test
	@Tag("Lab4Tests")
    public void accumulator_function_should_return_a_baked_pizza() {
        Pizza expectedPizza = Pizza.builder()
                .ref(ref)
                .eventLog(eventLog)
                .kitchenOrderRef(kitchenOrderRef)
                .size(Pizza.Size.MOYENNE)
                .build();
        expectedPizza.startPrep();
        expectedPizza.finishPrep();
        expectedPizza.commencerCuisson();
        expectedPizza.terminerCuisson();

        EvenementPizzaAjoutee pizzaAddedEvent = new EvenementPizzaAjoutee(ref, pizza.etat());
        pizza.accumulatorFunction().apply(pizza.identity(), pizzaAddedEvent);

        EvenementPizzaDressageCommencee pizzaPrepStartedEvent = new EvenementPizzaDressageCommencee(ref);
        pizza.accumulatorFunction().apply(pizza, pizzaPrepStartedEvent);

        EvenementPizzaDressageFinie pizzaPrepFinishedEvent = new EvenementPizzaDressageFinie(ref);
        pizza.accumulatorFunction().apply(pizza, pizzaPrepFinishedEvent);

        EvenementPizzaCuissonCommencee pizzaBakeStartedEvent = new EvenementPizzaCuissonCommencee(ref);
        pizza.accumulatorFunction().apply(pizza, pizzaBakeStartedEvent);

        EvenementPizzaCuissonFinie pizzaBakeFinishedEvent = new EvenementPizzaCuissonFinie(ref);
        assertThat(pizza.accumulatorFunction().apply(pizza, pizzaBakeFinishedEvent)).isEqualTo(expectedPizza);
    }
}

