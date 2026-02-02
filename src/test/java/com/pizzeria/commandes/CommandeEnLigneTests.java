package com.pizzeria.commandes;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.paiements.ReferencePaiement;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Matt Stine
 */
@DisplayName("An online order")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class CommandeEnLigneTests {

    private JournalDesEvenements journalDesEvenements;
    private CommandeEnLigne commandeEnLigne;
    private Pizza pizza;
    private ReferenceCommandeEnLigne ref;

    @BeforeEach
    public void setUp() {
        ref = new ReferenceCommandeEnLigne();
        journalDesEvenements = mock(JournalDesEvenements.class);
        commandeEnLigne = CommandeEnLigne.builder()
                .type(CommandeEnLigne.Type.RETRAIT)
                .journalDesEvenements(journalDesEvenements)
                .ref(ref)
                .build();
        pizza = Pizza.builder().size(Pizza.Size.MEDIUM).build();
    }

    @Test
    public void should_be_buildable() {
        assertThat(commandeEnLigne.isNew()).isTrue();
    }

    @Test
    public void should_default_to_creating_a_pickup_order() {
        assertThat(commandeEnLigne.isPickupOrder()).isTrue();
    }

    @Test
    public void should_be_able_to_create_delivery_order() {
        commandeEnLigne = CommandeEnLigne.builder()
                .type(CommandeEnLigne.Type.LIVRAISON)
                .journalDesEvenements(journalDesEvenements)
                .ref(new ReferenceCommandeEnLigne())
                .build();
        assertThat(commandeEnLigne.isDeliveryOrder()).isTrue();
    }

    @Test
    public void should_be_able_to_add_a_pizza() {
        commandeEnLigne.addPizza(pizza);
        assertThat(commandeEnLigne.getPizzas()).contains(pizza);
    }

    @Test
    public void should_publish_an_event_when_adding_a_pizza() {
        commandeEnLigne.addPizza(pizza);
        verify(journalDesEvenements)
                .publier(eq(new Theme("commandes")),
                        eq(new EvenementPizzaAjoutee(ref, pizza)));
    }

    @Test
    public void should_only_allow_adding_a_pizza_to_a_new_order() {
        commandeEnLigne.addPizza(pizza);
        commandeEnLigne.submit();
        assertThatIllegalStateException().isThrownBy(() -> commandeEnLigne.addPizza(pizza));
    }

    @Test
    public void should_update_its_state_when_it_receives_the_submit_order_command() {
        commandeEnLigne.addPizza(pizza);
        commandeEnLigne.submit();
        assertThat(commandeEnLigne.isSubmitted()).isTrue();
    }

    @Test
    public void should_publish_an_event_when_it_receives_the_submit_order_command() {
        commandeEnLigne.addPizza(Pizza.builder().size(Pizza.Size.MEDIUM).build());
        commandeEnLigne.submit();
        verify(journalDesEvenements)
                .publier(eq(new Theme("commandes")),
                        isA(EvenementCommandeEnLigneSoumise.class));
    }

    @Test
    public void should_require_at_least_one_pizza_in_its_state_to_handle_the_submit_order_command() {
        assertThatIllegalStateException()
                .isThrownBy(() -> commandeEnLigne.submit());
    }

    @Test
    public void should_only_handle_the_submit_order_command_from_the_new_state() {
        commandeEnLigne.addPizza(pizza);
        commandeEnLigne.submit();
        assertThatIllegalStateException().isThrownBy(commandeEnLigne::submit);
    }

    @Test
    public void should_calculate_its_price() {
        commandeEnLigne.addPizza(pizza);
        assertThat(commandeEnLigne.calculatePrice()).isEqualTo(Pizza.Size.MEDIUM.getPrice());
    }

    @Test
    public void should_update_its_state_when_it_receives_the_mark_paid_command() {
        commandeEnLigne.addPizza(pizza);
        commandeEnLigne.submit();
        commandeEnLigne.markPaid();
        assertThat(commandeEnLigne.isPaid()).isTrue();
    }

    @Test
    public void should_publish_an_event_when_it_receives_the_mark_paid_command() {
        commandeEnLigne.addPizza(pizza);
        verify(journalDesEvenements).publier(eq(new Theme("commandes")), isA(EvenementPizzaAjoutee.class));
        commandeEnLigne.submit();
        verify(journalDesEvenements).publier(eq(new Theme("commandes")), isA(EvenementCommandeEnLigneSoumise.class));
        commandeEnLigne.markPaid();
        verify(journalDesEvenements).publier(eq(new Theme("commandes")), isA(EvenementCommandeEnLignePayee.class));
    }

    @Test
    public void should_only_handle_the_mark_paid_command_from_the_submitted_state() {
        assertThatIllegalStateException().isThrownBy(commandeEnLigne::markPaid);
    }

    @Test
    public void should_publish_an_event_when_it_receives_the_assign_payment_reference_command() {
        ReferencePaiement paymentRef = new ReferencePaiement();
        commandeEnLigne.assignPaymentRef(paymentRef);

        verify(journalDesEvenements).publier(eq(new Theme("commandes")), isA(EvenementReferencePaiementAffectee.class));
    }
//accumulator_function_should_return_an_assembled_kitchen_order
    @Test
    public void accumulator_function_should_return_an_added_online_order() {
        EvenementCommandeEnLigneAjoutee orderAddedEvent = new EvenementCommandeEnLigneAjoutee(ref, commandeEnLigne.etat());
        assertThat(commandeEnLigne.fonctionAccumulateur().apply(commandeEnLigne.identite(), orderAddedEvent)).isEqualTo(commandeEnLigne);
    }

    @Test
    public void accumulator_function_should_return_an_online_order_with_an_added_pizza() {
        CommandeEnLigne expectedOnlineOrder = CommandeEnLigne.builder()
                .ref(ref)
                .type(CommandeEnLigne.Type.RETRAIT)
                .journalDesEvenements(journalDesEvenements)
                .build();
        expectedOnlineOrder.addPizza(pizza);

        EvenementPizzaAjoutee pae = new EvenementPizzaAjoutee(ref, pizza);

        assertThat(commandeEnLigne.fonctionAccumulateur().apply(commandeEnLigne, pae)).isEqualTo(expectedOnlineOrder);
    }

    @Test
    public void accumulator_function_should_return_a_submitted_online_order() {
        CommandeEnLigne expectedOnlineOrder = CommandeEnLigne.builder()
                .ref(ref)
                .type(CommandeEnLigne.Type.RETRAIT)
                .journalDesEvenements(journalDesEvenements)
                .build();
        expectedOnlineOrder.addPizza(pizza);
        expectedOnlineOrder.submit();

        EvenementPizzaAjoutee pae = new EvenementPizzaAjoutee(ref, pizza);
        commandeEnLigne.fonctionAccumulateur().apply(commandeEnLigne, pae);

        EvenementCommandeEnLigneSoumise ose = new EvenementCommandeEnLigneSoumise(ref);

        assertThat(commandeEnLigne.fonctionAccumulateur().apply(commandeEnLigne, ose)).isEqualTo(expectedOnlineOrder);
    }

    @Test
    public void accumulator_function_should_return_an_online_order_with_an_assigned_payment_reference() {
        CommandeEnLigne expectedOnlineOrder = CommandeEnLigne.builder()
                .ref(ref)
                .type(CommandeEnLigne.Type.RETRAIT)
                .journalDesEvenements(journalDesEvenements)
                .build();
        expectedOnlineOrder.addPizza(pizza);
        expectedOnlineOrder.submit();

        ReferencePaiement paymentRef = new ReferencePaiement();
        expectedOnlineOrder.assignPaymentRef(paymentRef);

        EvenementPizzaAjoutee pae = new EvenementPizzaAjoutee(ref, pizza);
        commandeEnLigne.fonctionAccumulateur().apply(commandeEnLigne, pae);

        EvenementCommandeEnLigneSoumise ose = new EvenementCommandeEnLigneSoumise(ref);
        commandeEnLigne.fonctionAccumulateur().apply(commandeEnLigne, ose);

        @SuppressWarnings("SpellCheckingInspection")
        EvenementReferencePaiementAffectee prae = new EvenementReferencePaiementAffectee(ref, paymentRef);
        assertThat(commandeEnLigne.fonctionAccumulateur().apply(commandeEnLigne, prae)).isEqualTo(expectedOnlineOrder);
    }

    @Test
    public void accumulator_function_should_return_a_paid_online_order() {
        CommandeEnLigne expectedOnlineOrder = CommandeEnLigne.builder()
                .ref(ref)
                .type(CommandeEnLigne.Type.RETRAIT)
                .journalDesEvenements(journalDesEvenements)
                .build();
        expectedOnlineOrder.addPizza(pizza);
        expectedOnlineOrder.submit();

        ReferencePaiement paymentRef = new ReferencePaiement();
        expectedOnlineOrder.assignPaymentRef(paymentRef);

        expectedOnlineOrder.markPaid();

        EvenementPizzaAjoutee pae = new EvenementPizzaAjoutee(ref, pizza);
        commandeEnLigne.fonctionAccumulateur().apply(commandeEnLigne, pae);

        EvenementCommandeEnLigneSoumise ose = new EvenementCommandeEnLigneSoumise(ref);
        commandeEnLigne.fonctionAccumulateur().apply(commandeEnLigne, ose);

        @SuppressWarnings("SpellCheckingInspection")
        EvenementReferencePaiementAffectee prae = new EvenementReferencePaiementAffectee(ref, paymentRef);
        commandeEnLigne.fonctionAccumulateur().apply(commandeEnLigne, prae);

        EvenementCommandeEnLignePayee ope = new EvenementCommandeEnLignePayee(ref);

        assertThat(commandeEnLigne.fonctionAccumulateur().apply(commandeEnLigne, ope)).isEqualTo(expectedOnlineOrder);
    }

}
