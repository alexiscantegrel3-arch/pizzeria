package com.pizzeria.commandes;

import com.pizzeria.infrastructure.evenements.adaptateurs.JounalDesEvenementsEnCours;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.paiements.ReferencePaiement;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Matt Stine
 */
@DisplayName("The integrated in-process event-sourced integrated online order repository")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class InProcessEventSourcedOnlineOrderRepositoryIntegrationTests {

    private DepotCommandeEnLigne repository;
    private CommandeEnLigne commandeEnLigne;
    private Pizza pizza;
    private JounalDesEvenementsEnCours eventLog;

    @BeforeEach
    public void setUp() {
        eventLog = JounalDesEvenementsEnCours.instance();
        repository = new InProcessEventSourcedOnlineOrderRepository(eventLog,
                new Theme("commandes"));
        ReferenceCommandeEnLigne ref = repository.nextIdentity();
        commandeEnLigne = CommandeEnLigne.builder()
                .ref(ref)
                .type(CommandeEnLigne.Type.RETRAIT)
                .journalDesEvenements(eventLog)
                .build();
        pizza = Pizza.builder().size(Pizza.Size.MEDIUM).build();
    }

    @AfterEach
    public void tearDown() {
        this.eventLog.purgeSubscribers();
        this.eventLog.purgeEvents();
    }

    @Test
    public void should_hydrate_an_online_order_when_found_by_its_payment_reference() {
        repository.add(commandeEnLigne);
        commandeEnLigne.addPizza(pizza);
        commandeEnLigne.submit();

        ReferencePaiement paymentRef = new ReferencePaiement();
        commandeEnLigne.assignPaymentRef(paymentRef);

        assertThat(repository.findByPaymentRef(paymentRef)).isEqualTo(commandeEnLigne);
    }
}
