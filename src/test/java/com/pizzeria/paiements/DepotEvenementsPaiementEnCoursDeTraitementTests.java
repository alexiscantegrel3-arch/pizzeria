package com.pizzeria.paiements;

import com.pizzeria.infrastructure.domain.valuetypes.Montant;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import org.junit.jupiter.api.*;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author Matt Stine
 */
@DisplayName("The in-process event-sourced payment repository")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class DepotEvenementsPaiementEnCoursDeTraitementTests {

    private DepotPaiement repository;
    private JournalDesEvenements journalDesEvenements;
    private ReferencePaiement ref;
    private Paiement paiement;

    @BeforeEach
    public void setUp() {
        journalDesEvenements = mock(JournalDesEvenements.class);
        repository = new DepotEvenementsPaiementEnCoursDeTraitement(journalDesEvenements,
                new Theme("paiements"));
        ref = repository.nextIdentity();
        paiement = Paiement.builder()
                .ref(ref)
                .montant(Montant.of(10, 0))
                .processeurDePaiement(mock(ProcesseurDePaiement.class))
                .journalDesEvenements(journalDesEvenements)
                .build();
    }

    @Test
    public void should_provide_the_next_available_identity() {
        assertThat(ref).isNotNull();
    }

    @Test
    public void should_publish_an_event_when_a_payment_is_added() {
        repository.add(paiement);
        PaymentAddedEvent event = new PaymentAddedEvent(paiement.getRef(), paiement.etat());
        verify(journalDesEvenements).publier(eq(new Theme("paiements")), eq(event));
    }

    @Test
    public void should_hydrate_an_added_payment_when_found_by_its_reference() {
        repository.add(paiement);

        when(journalDesEvenements.eventsBy(new Theme("paiements")))
                .thenReturn(Collections.singletonList(new PaymentAddedEvent(ref, paiement.etat())));


        assertThat(repository.findByRef(ref)).isEqualTo(paiement);
    }

    @Test
    public void should_hydrate_a_requested_payment_when_found_by_its_reference() {
        repository.add(paiement);
        paiement.request();

        when(journalDesEvenements.eventsBy(new Theme("paiements")))
                .thenReturn(Arrays.asList(new PaymentAddedEvent(ref, paiement.etat()),
                        new PaymentRequestedEvent(ref)));

        assertThat(repository.findByRef(ref)).isEqualTo(paiement);
    }

    @Test
    public void should_hydrate_a_successful_payment_when_found_by_its_reference() {
        repository.add(paiement);
        paiement.request();
        paiement.markSuccessful();

        when(journalDesEvenements.eventsBy(new Theme("paiements")))
                .thenReturn(Arrays.asList(new PaymentAddedEvent(ref, paiement.etat()),
                        new PaymentRequestedEvent(ref),
                        new PaymentSuccessfulEvent(ref)));

        assertThat(repository.findByRef(ref)).isEqualTo(paiement);
    }

    @Test
    public void should_hydrate_a_failed_payment_when_found_by_its_reference() {
        repository.add(paiement);
        paiement.request();
        paiement.markFailed();

        when(journalDesEvenements.eventsBy(new Theme("paiements")))
                .thenReturn(Arrays.asList(new PaymentAddedEvent(ref, paiement.etat()),
                        new PaymentRequestedEvent(ref),
                        new PaymentFailedEvent(ref)));

        assertThat(repository.findByRef(ref)).isEqualTo(paiement);
    }
}
