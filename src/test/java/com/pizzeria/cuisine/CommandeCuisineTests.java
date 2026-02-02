package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DisplayName("A kitchen order")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class CommandeCuisineTests {

    private CommandeCuisine commandeCuisine;
    private JournalDesEvenements journalDesEvenements;
    private ReferenceCommandeCuisine ref;
    private ReferenceCommandeEnLigne referenceCommandeEnLigne;

    @BeforeEach
    public void setUp() {
        journalDesEvenements = mock(JournalDesEvenements.class);
        ref = new ReferenceCommandeCuisine();
        referenceCommandeEnLigne = new ReferenceCommandeEnLigne();
        commandeCuisine = CommandeCuisine.builder()
                .ref(ref)
                .onlineOrderRef(referenceCommandeEnLigne)
                .journalDesEvenements(journalDesEvenements)
                .pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.PETITE).build())
                .pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.MOYENNE).build())
                .build();
    }

    @Test
    @Tag("Lab1Tests")
    public void should_be_buildable() {
        assertThat(commandeCuisine).isNotNull();
    }

    @Test
    @Tag("Lab1Tests")
    public void should_start_in_the_new_state() {
        assertThat(commandeCuisine.estNouvelle()).isTrue();
    }

    @Test
    @Tag("Lab1Tests")
    public void should_update_its_state_when_it_receives_the_start_prep_command() {
        commandeCuisine.commencerPreparation();
        assertThat(commandeCuisine.estEnPreparation()).isTrue();
    }

    @Test
    @Tag("Lab1Tests")
    public void should_only_start_prepping_if_it_is_in_the_new_state() {
        commandeCuisine.commencerPreparation();
        assertThatIllegalStateException().isThrownBy(commandeCuisine::commencerPreparation);
    }

    @Test
    @Tag("Lab1Tests")
    public void should_update_its_state_when_it_receives_the_start_bake_command() {
        commandeCuisine.commencerPreparation();
        commandeCuisine.commencerCuisson();
        assertThat(commandeCuisine.estEnCuisson()).isTrue();
    }

    @Test
    @Tag("Lab1Tests")
	public void should_only_start_baking_if_it_is_in_the_prepping_state() {
        assertThatIllegalStateException().isThrownBy(commandeCuisine::commencerCuisson);
    }

    @Test
    @Tag("Lab1Tests")
    public void should_update_its_state_when_it_receives_the_start_assembly_command() {
        commandeCuisine.commencerPreparation();
        commandeCuisine.commencerCuisson();
        commandeCuisine.commencerAssemblage();
        assertThat(commandeCuisine.hasStartedAssembly()).isTrue();
    }

    @Test
    @Tag("Lab1Tests")
    public void should_only_start_assembling_if_it_is_in_the_baking_state() {
        assertThatIllegalStateException().isThrownBy(commandeCuisine::commencerAssemblage);
    }

    @Test
    @Tag("Lab1Tests")
    public void should_update_its_state_when_it_receives_the_finish_assembly_command() {
        commandeCuisine.commencerPreparation();
        commandeCuisine.commencerCuisson();
        commandeCuisine.commencerAssemblage();
        commandeCuisine.terminerAssemblage();
        assertThat(commandeCuisine.aTermineAssemblage()).isTrue();
    }

    @Test
    @Tag("Lab1Tests")
    public void should_only_finish_assembling_if_it_is_in_the_assembling_state() {
        assertThatIllegalStateException().isThrownBy(commandeCuisine::terminerAssemblage);
    }

    @Test
    @Tag("Lab2Tests")
    public void should_publish_an_event_when_it_receives_the_start_prep_command() {
        commandeCuisine.commencerPreparation();
        verify(journalDesEvenements).publier(eq(new Theme("commandes-cuisine")), isA(EvenementCommandeCuisinePreparationCommencee.class));
    }

    @Test
    @Tag("Lab2Tests")
    public void should_publish_an_event_when_it_receives_the_start_bake_command() {
        commandeCuisine.commencerPreparation();
        commandeCuisine.commencerCuisson();
        verify(journalDesEvenements).publier(eq(new Theme("commandes-cuisine")), isA(EvenementCommandeCuisinePreparationCommencee.class));
        verify(journalDesEvenements).publier(eq(new Theme("commandes-cuisine")), isA(EvenementCommandeCuisineCuissonCommencee.class));
    }

    @Test
    @Tag("Lab2Tests")
    public void should_publish_an_event_when_it_receives_the_start_assembly_command() {
        commandeCuisine.commencerPreparation();
        commandeCuisine.commencerCuisson();
        commandeCuisine.commencerAssemblage();
        verify(journalDesEvenements).publier(eq(new Theme("commandes-cuisine")), isA(EvenementCommandeCuisinePreparationCommencee.class));
        verify(journalDesEvenements).publier(eq(new Theme("commandes-cuisine")), isA(EvenementCommandeCuisineCuissonCommencee.class));
        verify(journalDesEvenements).publier(eq(new Theme("commandes-cuisine")), isA(EvenementCommandeCuisineAssemblageCommence.class));
    }

    @Test
    @Tag("Lab2Tests")
    public void should_publish_an_event_when_it_receives_the_finish_assembly_command() {
        commandeCuisine.commencerPreparation();
        commandeCuisine.commencerCuisson();
        commandeCuisine.commencerAssemblage();
        commandeCuisine.terminerAssemblage();
        verify(journalDesEvenements).publier(eq(new Theme("commandes-cuisine")), isA(EvenementCommandeCuisinePreparationCommencee.class));
        verify(journalDesEvenements).publier(eq(new Theme("commandes-cuisine")), isA(EvenementCommandeCuisineCuissonCommencee.class));
        verify(journalDesEvenements).publier(eq(new Theme("commandes-cuisine")), isA(EvenementCommandeCuisineAssemblageCommence.class));
        verify(journalDesEvenements).publier(eq(new Theme("commandes-cuisine")), isA(EvenementCommandeCuisineAssemblageFini.class));
    }

    @Test
    @Tag("Lab4Tests")
    public void accumulator_function_should_return_an_added_kitchen_order() {
        EvenementCommandeCuisineAjoutee orderAddedEvent = new EvenementCommandeCuisineAjoutee(ref, commandeCuisine.etat());
        assertThat(commandeCuisine.fonctionAccumulateur().apply(commandeCuisine.identite(), orderAddedEvent)).isEqualTo(commandeCuisine);
    }

    @Test
    @Tag("Lab4Tests")
    public void accumulator_function_should_return_a_prepping_kitchen_order() {
        CommandeCuisine expectedKitchenOrder = CommandeCuisine.builder()
                .ref(ref)
                .onlineOrderRef(referenceCommandeEnLigne)
                .journalDesEvenements(journalDesEvenements)
                .pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.PETITE).build())
                .pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.MOYENNE).build())
                .build();
        expectedKitchenOrder.commencerPreparation();

        EvenementCommandeCuisineAjoutee orderAddedEvent = new EvenementCommandeCuisineAjoutee(ref, commandeCuisine.etat());
        commandeCuisine.fonctionAccumulateur().apply(commandeCuisine.identite(), orderAddedEvent);

        EvenementCommandeCuisinePreparationCommencee orderPrepStartedEvent = new EvenementCommandeCuisinePreparationCommencee(ref);
        assertThat(commandeCuisine.fonctionAccumulateur().apply(commandeCuisine, orderPrepStartedEvent)).isEqualTo(expectedKitchenOrder);
    }

    @Test
    @Tag("Lab4Tests")
    public void accumulator_function_should_return_a_baking_kitchen_order() {
        CommandeCuisine commandeCuisineAttendue = CommandeCuisine.builder()
                .ref(ref)
                .onlineOrderRef(referenceCommandeEnLigne)
                .journalDesEvenements(journalDesEvenements)
                .pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.PETITE).build())
                .pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.MOYENNE).build())
                .build();
        commandeCuisineAttendue.commencerPreparation();
        commandeCuisineAttendue.commencerCuisson();

        EvenementCommandeCuisineAjoutee orderAddedEvent = new EvenementCommandeCuisineAjoutee(ref, commandeCuisine.etat());
        commandeCuisine.fonctionAccumulateur().apply(commandeCuisine.identite(), orderAddedEvent);

        EvenementCommandeCuisinePreparationCommencee orderPrepStartedEvent = new EvenementCommandeCuisinePreparationCommencee(ref);
        commandeCuisine.fonctionAccumulateur().apply(commandeCuisine, orderPrepStartedEvent);

        EvenementCommandeCuisineCuissonCommencee orderBakeStartedEvent = new EvenementCommandeCuisineCuissonCommencee(ref);
        assertThat(commandeCuisine.fonctionAccumulateur().apply(commandeCuisine, orderBakeStartedEvent)).isEqualTo(commandeCuisineAttendue);
    }

    @Test
    @Tag("Lab4Tests")
    public void accumulator_function_should_return_an_assembling_kitchen_order() {
        CommandeCuisine commandeCuisineAttendue = CommandeCuisine.builder()
                .ref(ref)
                .onlineOrderRef(referenceCommandeEnLigne)
                .journalDesEvenements(journalDesEvenements)
                .pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.PETITE).build())
                .pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.MOYENNE).build())
                .build();
        commandeCuisineAttendue.commencerPreparation();
        commandeCuisineAttendue.commencerCuisson();
        commandeCuisineAttendue.commencerAssemblage();

        EvenementCommandeCuisineAjoutee orderAddedEvent = new EvenementCommandeCuisineAjoutee(ref, commandeCuisine.etat());
        commandeCuisine.fonctionAccumulateur().apply(commandeCuisine.identite(), orderAddedEvent);

        EvenementCommandeCuisinePreparationCommencee orderPrepStartedEvent = new EvenementCommandeCuisinePreparationCommencee(ref);
        commandeCuisine.fonctionAccumulateur().apply(commandeCuisine, orderPrepStartedEvent);

        EvenementCommandeCuisineCuissonCommencee orderBakeStartedEvent = new EvenementCommandeCuisineCuissonCommencee(ref);
        commandeCuisine.fonctionAccumulateur().apply(commandeCuisine, orderBakeStartedEvent);

        EvenementCommandeCuisineAssemblageCommence orderAssemblyStartedEvent = new EvenementCommandeCuisineAssemblageCommence(ref);
        assertThat(commandeCuisine.fonctionAccumulateur().apply(commandeCuisine, orderAssemblyStartedEvent)).isEqualTo(commandeCuisineAttendue);
    }

    @Test
    @Tag("Lab4Tests")
    public void accumulator_function_should_return_an_assembled_kitchen_order() {
        CommandeCuisine commandeCuisineAttendue = CommandeCuisine.builder()
                .ref(ref)
                .onlineOrderRef(referenceCommandeEnLigne)
                .journalDesEvenements(journalDesEvenements)
                .pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.PETITE).build())
                .pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.MOYENNE).build())
                .build();
        commandeCuisineAttendue.commencerPreparation();
        commandeCuisineAttendue.commencerCuisson();
        commandeCuisineAttendue.commencerAssemblage();
        commandeCuisineAttendue.terminerAssemblage();

        EvenementCommandeCuisineAjoutee orderAddedEvent = new EvenementCommandeCuisineAjoutee(ref, commandeCuisine.etat());
        commandeCuisine.fonctionAccumulateur().apply(commandeCuisine.identite(), orderAddedEvent);

        EvenementCommandeCuisinePreparationCommencee orderPrepStartedEvent = new EvenementCommandeCuisinePreparationCommencee(ref);
        commandeCuisine.fonctionAccumulateur().apply(commandeCuisine, orderPrepStartedEvent);

        EvenementCommandeCuisineCuissonCommencee orderBakeStartedEvent = new EvenementCommandeCuisineCuissonCommencee(ref);
        commandeCuisine.fonctionAccumulateur().apply(commandeCuisine, orderBakeStartedEvent);

        EvenementCommandeCuisineAssemblageCommence orderAssemblyStartedEvent = new EvenementCommandeCuisineAssemblageCommence(ref);
        commandeCuisine.fonctionAccumulateur().apply(commandeCuisine, orderAssemblyStartedEvent);

        EvenementCommandeCuisineAssemblageFini orderAssemblyFinishedEvent = new EvenementCommandeCuisineAssemblageFini(ref);
        assertThat(commandeCuisine.fonctionAccumulateur().apply(commandeCuisine, orderAssemblyFinishedEvent)).isEqualTo(commandeCuisineAttendue);
    }
}
