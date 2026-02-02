package com.pizzeria.paiements;

import com.pizzeria.infrastructure.domain.valuetypes.Montant;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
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
@DisplayName("A payment")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class PaiementTests {

    private JournalDesEvenements journalDesEvenements;
    private ProcesseurDePaiement processeurDePaiement;
    private Paiement paiement;
    private ReferencePaiement ref;

    @BeforeEach
    public void setUp() {
        processeurDePaiement = mock(ProcesseurDePaiement.class);
        journalDesEvenements = mock(JournalDesEvenements.class);
        ref = new ReferencePaiement();
        paiement = Paiement.builder()
                .montant(Montant.of(15, 0))
                .processeurDePaiement(processeurDePaiement)
                .journalDesEvenements(journalDesEvenements)
                .ref(ref)
                .build();
    }

    @Test
    public void should_start_in_the_new_state() {
        assertThat(paiement.isNew()).isTrue();
    }

    @Test
    public void should_request_a_payment_from_the_payment_processor() {
        paiement.request();
        assertThat(paiement.isRequested()).isTrue();
        verify(processeurDePaiement).request(paiement);
    }

    @Test
    public void should_publish_an_event_when_it_requests_a_payment_from_the_payment_processor() {
        paiement.request();
        verify(journalDesEvenements).publier(eq(new Theme("paiements")), isA(PaymentRequestedEvent.class));
    }

    @Test
    public void should_reflect_a_successful_payment() {
        paiement.request();
        paiement.markSuccessful();
        assertThat(paiement.isSuccessful()).isTrue();
    }

    @Test
    public void should_publish_an_event_when_a_payment_request_succeeds() {
        paiement.request();
        verify(journalDesEvenements).publier(eq(new Theme("paiements")), isA(PaymentRequestedEvent.class));
        paiement.markSuccessful();
        verify(journalDesEvenements).publier(eq(new Theme("paiements")), isA(PaymentSuccessfulEvent.class));
    }

    @Test
    public void should_reflect_a_failed_payment() {
        paiement.request();
        paiement.markFailed();
        assertThat(paiement.isFailed()).isTrue();
    }

    @Test
    public void should_publish_an_event_when_a_payment_request_fails() {
        paiement.request();
        verify(journalDesEvenements).publier(eq(new Theme("paiements")), isA(PaymentRequestedEvent.class));
        paiement.markFailed();
        verify(journalDesEvenements).publier(eq(new Theme("paiements")), isA(PaymentFailedEvent.class));
    }

    @Test
    public void should_only_request_payment_from_the_payment_processor_if_it_is_in_the_new_state() {
        paiement.request();
        paiement.markSuccessful();
        assertThatIllegalStateException().isThrownBy(paiement::request);
    }

    @Test
    public void should_only_mark_a_requested_payment_as_successful() {
        assertThatIllegalStateException().isThrownBy(paiement::markSuccessful);
    }

    @Test
    public void should_only_mark_a_requested_payment_as_failed() {
        assertThatIllegalStateException().isThrownBy(paiement::markFailed);
    }

    @Test
    public void accumulator_function_should_return_an_added_payment() {
        PaymentAddedEvent paymentAddedEvent = new PaymentAddedEvent(ref, paiement.etat());

        assertThat(paiement.fonctionAccumulateur().apply(paiement.identite(), paymentAddedEvent)).isEqualTo(paiement);
    }

    @Test
    public void accumulator_function_should_return_a_requested_payment() {
        Paiement expectedPayment = Paiement.builder()
                .ref(ref)
                .journalDesEvenements(journalDesEvenements)
                .processeurDePaiement(processeurDePaiement)
                .montant(Montant.of(15, 0))
                .build();
        expectedPayment.request();

        PaymentRequestedEvent pre = new PaymentRequestedEvent(ref);

        assertThat(paiement.fonctionAccumulateur().apply(paiement, pre)).isEqualTo(expectedPayment);
    }

    @Test
    public void accumulator_function_should_return_a_successful_payment() {
        Paiement expectedPayment = Paiement.builder()
                .ref(ref)
                .journalDesEvenements(journalDesEvenements)
                .processeurDePaiement(processeurDePaiement)
                .montant(Montant.of(15, 0))
                .build();
        expectedPayment.request();
        expectedPayment.markSuccessful();

        PaymentSuccessfulEvent pse = new PaymentSuccessfulEvent(ref);

        assertThat(paiement.fonctionAccumulateur().apply(paiement, pse)).isEqualTo(expectedPayment);
    }

    @Test
    public void accumulator_function_should_return_a_failed_payment() {
        Paiement expectedPayment = Paiement.builder()
                .ref(ref)
                .journalDesEvenements(journalDesEvenements)
                .processeurDePaiement(processeurDePaiement)
                .montant(Montant.of(15, 0))
                .build();
        expectedPayment.request();
        expectedPayment.markFailed();

        PaymentFailedEvent pfe = new PaymentFailedEvent(ref);

        assertThat(paiement.fonctionAccumulateur().apply(paiement, pfe)).isEqualTo(expectedPayment);
    }

    @Test
    public void accumulator_function_should_throw_an_exception_with_an_unknown_event_type() {
        assertThatIllegalStateException().isThrownBy(() -> paiement.fonctionAccumulateur().apply(paiement, () -> null));
    }

}
