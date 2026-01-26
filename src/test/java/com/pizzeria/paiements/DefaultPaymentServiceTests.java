package com.pizzeria.paiements;

import com.pizzeria.infrastructure.domain.valuetypes.Montant;
import com.pizzeria.infrastructure.evenements.ports.GestionnaireEvenements;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author Matt Stine
 */
@DisplayName("The default payment service")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class DefaultPaymentServiceTests {

    private ProcesseurDePaiement processor;
    private DepotPaiement repository;
    private JournalDesEvenements journalDesEvenements;
    private DefaultPaymentService paymentService;

    @BeforeEach
    public void setUp() {
        processor = mock(ProcesseurDePaiement.class);
        repository = mock(DepotPaiement.class);
        journalDesEvenements = mock(JournalDesEvenements.class);
        paymentService = new DefaultPaymentService(processor, repository, journalDesEvenements);
    }

    @Test
    public void should_subscribe_to_the_payment_processor_topic() {
        verify(journalDesEvenements).souscrire(eq(new Theme("payment_processor")), isA(GestionnaireEvenements.class));
    }

    @Test
    public void should_create_a_payment() {
        ReferencePaiement ref = new ReferencePaiement();
        when(repository.nextIdentity()).thenReturn(ref);

        Paiement paiement = Paiement.builder()
                .montant(Montant.of(10, 0))
                .ref(ref)
                .processeurDePaiement(processor)
                .journalDesEvenements(journalDesEvenements)
                .build();

        assertThat(ref)
                .isEqualTo(paymentService.createPaymentOf(Montant.of(10, 0)));

        verify(repository).add(eq(paiement));
    }

    @Test
    public void should_request_a_payment_from_the_payment_processor() {
        ReferencePaiement ref = new ReferencePaiement();
        Paiement paiement = Paiement.builder()
                .montant(Montant.of(10, 0))
                .ref(ref)
                .processeurDePaiement(processor)
                .journalDesEvenements(journalDesEvenements)
                .build();
        when(repository.findByRef(ref)).thenReturn(paiement);

        paymentService.requestPaymentFor(ref);

        assertThat(paiement.isRequested()).isTrue();
    }

}
