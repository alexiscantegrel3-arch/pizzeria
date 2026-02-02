package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import org.junit.jupiter.api.*;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@DisplayName("The in-process event-sourced kitchen order repository")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class DepotEvenementsCommandeCuisineEnCoursDeTraitementTests {

    private DepotCommandeCuisine repository;
    private JournalDesEvenements journalDesEvenements;
    private ReferenceCommandeCuisine ref;
    private CommandeCuisine kitchenOrder;

    @BeforeEach
    public void setUp() {
        journalDesEvenements = mock(JournalDesEvenements.class);
        repository = new DepotEvenementsCommandeCuisineEnCoursDeTraitement(journalDesEvenements,
                new Theme("commandes-cuisine"));
        ref = repository.nextIdentity();
        kitchenOrder = CommandeCuisine.builder()
                .ref(ref)
                .onlineOrderRef(new ReferenceCommandeEnLigne())
                .pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.MOYENNE).build())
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
    public void should_publish_an_event_when_a_kitchen_order_is_added() {
        repository.add(kitchenOrder);
        assertThat(kitchenOrder.etat()).isNotNull();
        EvenementCommandeCuisineAjoutee event = new EvenementCommandeCuisineAjoutee(ref, kitchenOrder.etat());
        verify(journalDesEvenements).publier(eq(new Theme("commandes-cuisine")), eq(event));
    }


    @Test
    @Tag("Lab4Tests")
    public void should_hydrate_a_kitchen_order_when_found_by_its_reference() {
        repository.add(kitchenOrder);

        when(journalDesEvenements.eventsBy(new Theme("commandes-cuisine")))
                .thenReturn(Collections.singletonList(new EvenementCommandeCuisineAjoutee(ref, kitchenOrder.etat())));

        assertThat(repository.findByRef(ref)).isEqualTo(kitchenOrder);
    }

    @Test
    @Tag("Lab4Tests")
    public void should_hydrate_a_prepping_kitchen_order_when_found_by_its_reference() {
        repository.add(kitchenOrder);
        kitchenOrder.commencerPreparation();

        when(journalDesEvenements.eventsBy(new Theme("commandes-cuisine")))
                .thenReturn(Arrays.asList(new EvenementCommandeCuisineAjoutee(ref, kitchenOrder.etat()),
                        new EvenementCommandeCuisinePreparationCommencee(ref)));

        assertThat(repository.findByRef(ref)).isEqualTo(kitchenOrder);
    }

    @Test
    @Tag("Lab4Tests")
    public void should_hydrate_a_baking_kitchen_order_when_found_by_its_reference() {
        repository.add(kitchenOrder);
        kitchenOrder.commencerPreparation();
        kitchenOrder.commencerCuisson();

        when(journalDesEvenements.eventsBy(new Theme("commandes-cuisine")))
                .thenReturn(Arrays.asList(new EvenementCommandeCuisineAjoutee(ref, kitchenOrder.etat()),
                        new EvenementCommandeCuisinePreparationCommencee(ref),
                        new EvenementCommandeCuisineCuissonCommencee(ref)));

        assertThat(repository.findByRef(ref)).isEqualTo(kitchenOrder);
    }

    @Test
    @Tag("Lab4Tests")
    public void should_hydrate_an_assembling_kitchen_order_when_found_by_its_reference() {
        repository.add(kitchenOrder);
        kitchenOrder.commencerPreparation();
        kitchenOrder.commencerCuisson();
        kitchenOrder.commencerAssemblage();

        when(journalDesEvenements.eventsBy(new Theme("commandes-cuisine")))
                .thenReturn(Arrays.asList(new EvenementCommandeCuisineAjoutee(ref, kitchenOrder.etat()),
                        new EvenementCommandeCuisinePreparationCommencee(ref),
                        new EvenementCommandeCuisineCuissonCommencee(ref),
                        new EvenementCommandeCuisineAssemblageCommence(ref)));

        assertThat(repository.findByRef(ref)).isEqualTo(kitchenOrder);
    }

    @Test
    @Tag("Lab4Tests")
    public void should_hydrate_an_assembled_kitchen_order_when_found_by_its_reference() {
        repository.add(kitchenOrder);
        kitchenOrder.commencerPreparation();
        kitchenOrder.commencerCuisson();
        kitchenOrder.commencerAssemblage();
        kitchenOrder.terminerAssemblage();

        when(journalDesEvenements.eventsBy(new Theme("commandes-cuisine")))
                .thenReturn(Arrays.asList(new EvenementCommandeCuisineAjoutee(ref, kitchenOrder.etat()),
                        new EvenementCommandeCuisinePreparationCommencee(ref),
                        new EvenementCommandeCuisineCuissonCommencee(ref),
                        new EvenementCommandeCuisineAssemblageCommence(ref),
                        new EvenementCommandeCuisineAssemblageFini(ref)));

        assertThat(repository.findByRef(ref)).isEqualTo(kitchenOrder);
    }
}
