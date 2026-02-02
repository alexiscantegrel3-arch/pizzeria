package com.pizzeria.commandes;

import com.pizzeria.infrastructure.domain.valuetypes.Montant;
import com.pizzeria.infrastructure.evenements.ports.GestionnaireEvenements;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.paiements.ReferencePaiement;
import com.pizzeria.paiements.ServicePaiement;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author Matt Stine
 */
@DisplayName("The default ordering service")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class DefaultOrderingServiceTests {

    private JournalDesEvenements journalDesEvenements;
    private DepotCommandeEnLigne repository;
    private ServiceCommandes serviceCommandes;
    private ServicePaiement servicePaiement;

    @BeforeEach
    public void setUp() {
        journalDesEvenements = mock(JournalDesEvenements.class);
        repository = mock(DepotCommandeEnLigne.class);
        servicePaiement = mock(ServicePaiement.class);
        serviceCommandes = new DefaultOrderingService(journalDesEvenements, repository, servicePaiement);
    }

    @Test
    public void should_subscribe_to_payments_topic() {
        verify(journalDesEvenements).souscrire(eq(new Theme("paiements")), isA(GestionnaireEvenements.class));
    }

    @Test
    public void should_add_an_online_order_to_the_repository_when_it_receives_the_create_order_command() {
        when(repository.nextIdentity()).thenReturn(new ReferenceCommandeEnLigne());
        serviceCommandes.createOrder(CommandeEnLigne.Type.RETRAIT);
        verify(repository).add(isA(CommandeEnLigne.class));
    }

    @Test
    public void should_return_the_online_order_reference_when_it_receives_the_create_order_command() {
        ReferenceCommandeEnLigne ref = new ReferenceCommandeEnLigne();
        when(repository.nextIdentity()).thenReturn(ref);
        ReferenceCommandeEnLigne onlineOrderRef = serviceCommandes.createOrder(CommandeEnLigne.Type.RETRAIT);
        assertThat(onlineOrderRef).isEqualTo(onlineOrderRef);
    }

    @Test
    public void should_add_a_pizza_to_an_online_order_when_it_receives_the_add_pizza_command() {
        ReferenceCommandeEnLigne onlineOrderRef = new ReferenceCommandeEnLigne();
        CommandeEnLigne commandeEnLigne = CommandeEnLigne.builder()
                .type(CommandeEnLigne.Type.RETRAIT)
                .journalDesEvenements(journalDesEvenements)
                .ref(onlineOrderRef)
                .build();

        when(repository.findByRef(onlineOrderRef)).thenReturn(commandeEnLigne);

        Pizza pizza = Pizza.builder().size(Pizza.Size.MEDIUM).build();
        serviceCommandes.ajouterPizza(onlineOrderRef, pizza);

        assertThat(commandeEnLigne.getPizzas()).contains(pizza);
    }

    @Test
    public void should_request_payment_for_an_order_when_it_receives_the_request_payment_command() {
        ReferenceCommandeEnLigne onlineOrderRef = new ReferenceCommandeEnLigne();
        CommandeEnLigne commandeEnLigne = CommandeEnLigne.builder()
                .type(CommandeEnLigne.Type.RETRAIT)
                .journalDesEvenements(journalDesEvenements)
                .ref(onlineOrderRef)
                .build();
        when(repository.findByRef(onlineOrderRef)).thenReturn(commandeEnLigne);

        ReferencePaiement paymentRef = new ReferencePaiement();
        when(servicePaiement.createPaymentOf(Montant.of(10, 0))).thenReturn(paymentRef);

        serviceCommandes.requestPayment(onlineOrderRef);
        assertThat(commandeEnLigne.getPaymentRef()).isEqualTo(paymentRef);

        verify(servicePaiement).requestPaymentFor(eq(paymentRef));
    }

    @Test
    public void should_return_an_online_order_when_found_by_its_reference() {
        ReferenceCommandeEnLigne onlineOrderRef = new ReferenceCommandeEnLigne();
        CommandeEnLigne commandeEnLigne = CommandeEnLigne.builder()
                .type(CommandeEnLigne.Type.RETRAIT)
                .journalDesEvenements(journalDesEvenements)
                .ref(onlineOrderRef)
                .build();
        when(repository.findByRef(onlineOrderRef)).thenReturn(commandeEnLigne);

        assertThat(serviceCommandes.findByRef(onlineOrderRef)).isEqualTo(commandeEnLigne);
    }

}
