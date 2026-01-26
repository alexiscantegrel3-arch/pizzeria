package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.ports.GestionnaireEvenements;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import org.junit.jupiter.api.*;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@DisplayName("The in-process event-sourced pizza repository")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class DepotEvenementPizzaEnCoursDeTraitementTests {

    private DepotPizza repository;
    private JournalDesEvenements journalDesEvenements;
    private ReferencePizza ref;
    private Pizza pizza;

    @BeforeEach
    public void setUp() {
        journalDesEvenements = mock(JournalDesEvenements.class);
        repository = new DepotEvenementPizzaEnCoursDeTraitement(journalDesEvenements,
                new Theme("pizzas"));
        ref = repository.nextIdentity();
        pizza = Pizza.builder()
                .ref(ref)
                .size(Pizza.Size.MOYENNE)
                .referenceCommandeCuisine(new ReferenceCommandeCuisine())
                .journalDesEvenements(journalDesEvenements)
                .build();
    }

    @Test
    @Tag("Lab3Tests")
    public void should_provide_the_next_available_identity() {
        assertThat(ref.getReference()).isNotNull();
    }

    @Test
    @Tag("Lab3Tests")
    public void should_publish_an_event_when_a_pizza_is_added() {
        repository.add(pizza);
        assertThat(pizza.etat()).isNotNull();
        EvenementPizzaAjoutee event = new EvenementPizzaAjoutee(ref, pizza.etat());
        verify(journalDesEvenements).publier(eq(new Theme("pizzas")), eq(event));
    }

    @Test
    @Tag("Lab4Tests")
    public void should_hydrate_a_pizza_when_found_by_its_reference() {
        repository.add(pizza);

        when(journalDesEvenements.eventsBy(new Theme("pizzas")))
                .thenReturn(Collections.singletonList(new EvenementPizzaAjoutee(ref, pizza.etat())));

        assertThat(repository.findByRef(ref)).isEqualTo(pizza);
    }

    @Test
    @Tag("Lab4Tests")
    public void should_hydrate_a_prepping_pizza_when_found_by_its_reference() {
        repository.add(pizza);
        pizza.commencerPreparation();

        when(journalDesEvenements.eventsBy(new Theme("pizzas")))
                .thenReturn(Arrays.asList(new EvenementPizzaAjoutee(ref, pizza.etat()),
                        new EvenementPizzaDressageCommencee(ref)));

        assertThat(repository.findByRef(ref)).isEqualTo(pizza);
    }

    @Test
    @Tag("Lab4Tests")
    public void should_hydrate_a_prepped_pizza_when_found_by_its_reference() {
        repository.add(pizza);
        pizza.commencerPreparation();
        pizza.terminerPreparation();

        when(journalDesEvenements.eventsBy(new Theme("pizzas")))
                .thenReturn(Arrays.asList(new EvenementPizzaAjoutee(ref, pizza.etat()),
                        new EvenementPizzaDressageCommencee(ref),
                        new EvenementPizzaDressageFinie(ref)));

        assertThat(repository.findByRef(ref)).isEqualTo(pizza);
    }

    @Test
    @Tag("Lab4Tests")
    public void should_hydrate_a_baking_pizza_when_found_by_its_reference() {
        repository.add(pizza);
        pizza.commencerPreparation();
        pizza.terminerPreparation();
        pizza.commencerCuisson();

        when(journalDesEvenements.eventsBy(new Theme("pizzas")))
                .thenReturn(Arrays.asList(new EvenementPizzaAjoutee(ref, pizza.etat()),
                        new EvenementPizzaDressageCommencee(ref),
                        new EvenementPizzaDressageFinie(ref),
                        new EvenementPizzaCuissonCommencee(ref)));

        assertThat(repository.findByRef(ref)).isEqualTo(pizza);
    }

    @Test
    @Tag("Lab4Tests")
    public void should_hydrate_a_baked_pizza_when_found_by_its_reference() {
        repository.add(pizza);
        pizza.commencerPreparation();
        pizza.terminerPreparation();
        pizza.commencerCuisson();
        pizza.terminerCuisson();

        when(journalDesEvenements.eventsBy(new Theme("pizzas")))
                .thenReturn(Arrays.asList(new EvenementPizzaAjoutee(ref, pizza.etat()),
                        new EvenementPizzaDressageCommencee(ref),
                        new EvenementPizzaDressageFinie(ref),
                        new EvenementPizzaCuissonCommencee(ref),
                        new EvenementPizzaCuissonFinie(ref)));

        assertThat(repository.findByRef(ref)).isEqualTo(pizza);
    }

    @Test
    @Tag("Lab5Tests")
    public void should_subscribe_to_the_pizzas_topic() {
        verify(journalDesEvenements).souscrire(eq(new Theme("pizzas")), isA(GestionnaireEvenements.class));
    }
}
