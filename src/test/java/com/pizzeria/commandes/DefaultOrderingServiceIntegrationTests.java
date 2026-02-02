package com.pizzeria.commandes;

import com.pizzeria.infrastructure.evenements.adaptateurs.JounalDesEvenementsEnCours;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.paiements.ReferencePaiement;
import com.pizzeria.paiements.ServicePaiement;
import com.pizzeria.paiements.PaymentSuccessfulEvent;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * @author Matt Stine
 */
@DisplayName("The integrated default ordering service")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class DefaultOrderingServiceIntegrationTests {

    private JounalDesEvenementsEnCours eventLog;
    private DepotCommandeEnLigne repository;

    @BeforeEach
    public void setUp() {
        eventLog = JounalDesEvenementsEnCours.instance();
        repository = new InProcessEventSourcedOnlineOrderRepository(eventLog,
                new Theme("commandes"));
        new DefaultOrderingService(eventLog, repository, mock(ServicePaiement.class));
    }

    @AfterEach
    public void tearDown() {
        this.eventLog.purgeSubscribers();
        this.eventLog.purgeEvents();
    }

    @Test
    public void should_mark_an_online_order_as_paid_when_it_receives_a_PaymentSuccessfulEvent() {
        ReferenceCommandeEnLigne onlineOrderRef = new ReferenceCommandeEnLigne();
        CommandeEnLigne commandeEnLigne = CommandeEnLigne.builder()
                .type(CommandeEnLigne.Type.RETRAIT)
                .journalDesEvenements(eventLog)
                .ref(onlineOrderRef)
                .build();
        repository.add(commandeEnLigne);
        commandeEnLigne.addPizza(Pizza.builder().size(Pizza.Size.MEDIUM).build());
        commandeEnLigne.submit();
        ReferencePaiement paymentRef = new ReferencePaiement();
        commandeEnLigne.assignPaymentRef(paymentRef);

        eventLog.publier(new Theme("paiements"), new PaymentSuccessfulEvent(paymentRef));

        commandeEnLigne = repository.findByRef(onlineOrderRef);
        assertThat(commandeEnLigne.isPaid()).isTrue();
    }
}
