package com.pizzeria.paiements;

import com.pizzeria.infrastructure.domain.valuetypes.Montant;
import com.pizzeria.infrastructure.evenements.adaptateurs.JounalDesEvenementsEnCours;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * @author Matt Stine
 */
@DisplayName("The integrated default payment service")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class ServicePaymentDefautIntegrationTests {

    private JounalDesEvenementsEnCours journal;
    private DepotPaiement depot;
    private ProcesseurDePaiement processor;

    @BeforeEach
    public void setUp() {
        journal = JounalDesEvenementsEnCours.instance();
        depot = new DepotEvenementsPaiementEnCoursDeTraitement(journal,
                new Theme("paiements"));
        processor = mock(ProcesseurDePaiement.class);
        new ServicePaymentDefaut(processor,
                depot,
                journal);
    }

    @AfterEach
    public void tearDown() {
        this.journal.purgeSubscribers();
        this.journal.purgeEvents();
    }

    @Test
    public void should_mark_a_payment_as_successful_when_it_receives_the_PaymentProcessedEvent_with_successful_status() {
        ReferencePaiement ref = new ReferencePaiement();
        Paiement paiement = Paiement.builder()
                .journalDesEvenements(journal)
                .processeurDePaiement(processor)
                .montant(Montant.of(10, 0))
                .ref(ref)
                .build();
        depot.add(paiement);
        paiement.request();

        journal.publier(new Theme("payment_processor"), new PaymentProcessedEvent(ref, PaymentProcessedEvent.Status.SUCCESSFUL));

        paiement = depot.findByRef(ref);
        assertThat(paiement.isSuccessful()).isTrue();
    }

    @Test
    public void should_mark_a_payment_as_failed_when_it_receives_the_PaymentProcessedEvent_with_failed_status() {
        ReferencePaiement ref = new ReferencePaiement();
        Paiement paiement = Paiement.builder()
                .journalDesEvenements(journal)
                .processeurDePaiement(processor)
                .montant(Montant.of(10, 0))
                .ref(ref)
                .build();
        depot.add(paiement);
        paiement.request();

        journal.publier(new Theme("payment_processor"), new PaymentProcessedEvent(ref, PaymentProcessedEvent.Status.FAILED));

        paiement = depot.findByRef(ref);
        assertThat(paiement.isFailed()).isTrue();
    }
}
