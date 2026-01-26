package com.pizzeria.commandes;

import com.pizzeria.infrastructure.domain.valuetypes.Amount;
import com.pizzeria.infrastructure.events.ports.EventHandler;
import com.pizzeria.infrastructure.events.ports.EventLog;
import com.pizzeria.infrastructure.events.ports.Topic;
import com.pizzeria.paiements.PaymentReference;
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

    private EventLog eventLog;
    private OnlineOrderRepository repository;
    private OrderingService orderingService;
    private ServicePaiement servicePaiement;

    @BeforeEach
    public void setUp() {
        eventLog = mock(EventLog.class);
        repository = mock(OnlineOrderRepository.class);
        servicePaiement = mock(ServicePaiement.class);
        orderingService = new DefaultOrderingService(eventLog, repository, servicePaiement);
    }

    @Test
    public void should_subscribe_to_payments_topic() {
        verify(eventLog).subscribe(eq(new Topic("payments")), isA(EventHandler.class));
    }

    @Test
    public void should_add_an_online_order_to_the_repository_when_it_receives_the_create_order_command() {
        when(repository.nextIdentity()).thenReturn(new OnlineOrderReference());
        orderingService.createOrder(OnlineOrder.Type.PICKUP);
        verify(repository).add(isA(OnlineOrder.class));
    }

    @Test
    public void should_return_the_online_order_reference_when_it_receives_the_create_order_command() {
        OnlineOrderReference ref = new OnlineOrderReference();
        when(repository.nextIdentity()).thenReturn(ref);
        OnlineOrderReference onlineOrderRef = orderingService.createOrder(OnlineOrder.Type.PICKUP);
        assertThat(onlineOrderRef).isEqualTo(onlineOrderRef);
    }

    @Test
    public void should_add_a_pizza_to_an_online_order_when_it_receives_the_add_pizza_command() {
        OnlineOrderReference onlineOrderRef = new OnlineOrderReference();
        OnlineOrder onlineOrder = OnlineOrder.builder()
                .type(OnlineOrder.Type.PICKUP)
                .eventLog(eventLog)
                .ref(onlineOrderRef)
                .build();

        when(repository.findByRef(onlineOrderRef)).thenReturn(onlineOrder);

        Pizza pizza = Pizza.builder().size(Pizza.Size.MEDIUM).build();
        orderingService.addPizza(onlineOrderRef, pizza);

        assertThat(onlineOrder.getPizzas()).contains(pizza);
    }

    @Test
    public void should_request_payment_for_an_order_when_it_receives_the_request_payment_command() {
        OnlineOrderReference onlineOrderRef = new OnlineOrderReference();
        OnlineOrder onlineOrder = OnlineOrder.builder()
                .type(OnlineOrder.Type.PICKUP)
                .eventLog(eventLog)
                .ref(onlineOrderRef)
                .build();
        when(repository.findByRef(onlineOrderRef)).thenReturn(onlineOrder);

        PaymentReference paymentRef = new PaymentReference();
        when(servicePaiement.createPaymentOf(Amount.of(10, 0))).thenReturn(paymentRef);

        orderingService.requestPayment(onlineOrderRef);
        assertThat(onlineOrder.getPaymentRef()).isEqualTo(paymentRef);

        verify(servicePaiement).requestPaymentFor(eq(paymentRef));
    }

    @Test
    public void should_return_an_online_order_when_found_by_its_reference() {
        OnlineOrderReference onlineOrderRef = new OnlineOrderReference();
        OnlineOrder onlineOrder = OnlineOrder.builder()
                .type(OnlineOrder.Type.PICKUP)
                .eventLog(eventLog)
                .ref(onlineOrderRef)
                .build();
        when(repository.findByRef(onlineOrderRef)).thenReturn(onlineOrder);

        assertThat(orderingService.findByRef(onlineOrderRef)).isEqualTo(onlineOrder);
    }

}
