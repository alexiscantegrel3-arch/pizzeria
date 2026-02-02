package com.pizzeria.commandes;
import com.pizzeria.infrastructure.evenements.ports.GestionnaireEvenements;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.paiements.ReferencePaiement;
import org.junit.jupiter.api.*;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author Matt Stine
 */
@DisplayName("The in-process event-sourced online order repository")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class InProcessEventSourcedOnlineOrderRepositoryTests {

    private DepotCommandeEnLigne repository;
    private JournalDesEvenements journalDesEvenements;
    private ReferenceCommandeEnLigne ref;
    private CommandeEnLigne commandeEnLigne;
    private Pizza pizza;

    @BeforeEach
    public void setUp() {
        journalDesEvenements = mock(JournalDesEvenements.class);
        repository = new InProcessEventSourcedOnlineOrderRepository(journalDesEvenements,
                new Theme("commandes"));
        ref = repository.nextIdentity();
        commandeEnLigne = CommandeEnLigne.builder()
                .ref(ref)
                .type(CommandeEnLigne.Type.RETRAIT)
                .journalDesEvenements(journalDesEvenements)
                .build();
        pizza = Pizza.builder().size(Pizza.Size.MEDIUM).build();
    }

    @Test
    public void should_provide_the_next_available_identity() {
        assertThat(ref).isNotNull();
    }

    @Test
    public void should_publish_an_event_when_an_online_order_is_added() {
        repository.add(commandeEnLigne);
        EvenementCommandeEnLigneAjoutee event = new EvenementCommandeEnLigneAjoutee(commandeEnLigne.getRef(), commandeEnLigne.etat());
        verify(journalDesEvenements).publier(eq(new Theme("commandes")), eq(event));
    }

    @Test
    public void should_hydrate_an_online_order_when_found_by_its_reference() {
        repository.add(commandeEnLigne);

        when(journalDesEvenements.eventsBy(new Theme("commandes")))
                .thenReturn(Collections.singletonList(new EvenementCommandeEnLigneAjoutee(ref, commandeEnLigne.etat())));

        assertThat(repository.findByRef(ref)).isEqualTo(commandeEnLigne);
    }

    @Test
    public void should_hydrate_an_online_order_with_a_pizza_when_found_by_its_reference() {
        repository.add(commandeEnLigne);
        commandeEnLigne.addPizza(pizza);

        when(journalDesEvenements.eventsBy(new Theme("commandes")))
                .thenReturn(Arrays.asList(new EvenementCommandeEnLigneAjoutee(ref, commandeEnLigne.etat()),
                        new EvenementPizzaAjoutee(ref, pizza)));

        assertThat(repository.findByRef(ref)).isEqualTo(commandeEnLigne);
    }

    @Test
    public void should_hydrate_a_submitted_online_order_when_found_by_its_reference() {
        repository.add(commandeEnLigne);
        commandeEnLigne.addPizza(pizza);
        commandeEnLigne.submit();

        when(journalDesEvenements.eventsBy(new Theme("commandes")))
                .thenReturn(Arrays.asList(new EvenementCommandeEnLigneAjoutee(ref, commandeEnLigne.etat()),
                        new EvenementPizzaAjoutee(ref, pizza),
                        new EvenementCommandeEnLigneSoumise(ref)));

        assertThat(repository.findByRef(ref)).isEqualTo(commandeEnLigne);
    }

    @Test
    public void should_hydrate_an_online_order_with_an_assigned_payment_reference_when_found_by_its_reference() {
        repository.add(commandeEnLigne);
        commandeEnLigne.addPizza(pizza);
        commandeEnLigne.submit();

        ReferencePaiement paymentRef = new ReferencePaiement();
        commandeEnLigne.assignPaymentRef(paymentRef);

        when(journalDesEvenements.eventsBy(new Theme("commandes")))
                .thenReturn(Arrays.asList(new EvenementCommandeEnLigneAjoutee(ref, commandeEnLigne.etat()),
                        new EvenementPizzaAjoutee(ref, pizza),
                        new EvenementCommandeEnLigneSoumise(ref),
                        new EvenementReferencePaiementAffectee(ref, paymentRef)));

        assertThat(repository.findByRef(ref)).isEqualTo(commandeEnLigne);
    }

    @Test
    public void should_hydrate_a_paid_online_order_when_found_by_its_reference() {
        repository.add(commandeEnLigne);
        commandeEnLigne.addPizza(pizza);
        commandeEnLigne.submit();

        ReferencePaiement paymentRef = new ReferencePaiement();
        commandeEnLigne.assignPaymentRef(paymentRef);

        commandeEnLigne.markPaid();

        when(journalDesEvenements.eventsBy(new Theme("commandes")))
                .thenReturn(Arrays.asList(new EvenementCommandeEnLigneAjoutee(ref, commandeEnLigne.etat()),
                        new EvenementPizzaAjoutee(ref, pizza),
                        new EvenementCommandeEnLigneSoumise(ref),
                        new EvenementReferencePaiementAffectee(ref, paymentRef),
                        new EvenementCommandeEnLignePayee(ref)));

        assertThat(repository.findByRef(ref)).isEqualTo(commandeEnLigne);
    }

    @Test
    public void should_subscribe_to_the_ordering_topic() {
        verify(journalDesEvenements).souscrire(eq(new Theme("commandes")), isA(GestionnaireEvenements.class));
    }

}
