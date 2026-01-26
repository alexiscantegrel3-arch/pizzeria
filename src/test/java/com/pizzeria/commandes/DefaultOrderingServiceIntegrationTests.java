package com.pizzeria.commandes;

import com.pizzeria.infrastructure.events.adapters.InProcessEventLog;
import com.pizzeria.infrastructure.events.ports.Topic;
import com.pizzeria.paiements.PaymentReference;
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

    private InProcessEventLog eventLog;
    private OnlineOrderRepository repository;

    @BeforeEach
    public void setUp() {
        eventLog = InProcessEventLog.instance();
        repository = new InProcessEventSourcedOnlineOrderRepository(eventLog,
                new Topic("ordering"));
        new DefaultOrderingService(eventLog, repository, mock(ServicePaiement.class));
    }

    @AfterEach
    public void tearDown() {
        this.eventLog.purgeSubscribers();
        this.eventLog.purgeEvents();
    }

    @Test
    public void should_mark_an_online_order_as_paid_when_it_receives_a_PaymentSuccessfulEvent() {
        OnlineOrderReference onlineOrderRef = new OnlineOrderReference();
        OnlineOrder onlineOrder = OnlineOrder.builder()
                .type(OnlineOrder.Type.PICKUP)
                .eventLog(eventLog)
                .ref(onlineOrderRef)
                .build();
        repository.add(onlineOrder);
        onlineOrder.addPizza(Pizza.builder().size(Pizza.Size.MEDIUM).build());
        onlineOrder.submit();
        PaymentReference paymentRef = new PaymentReference();
        onlineOrder.assignPaymentRef(paymentRef);

        eventLog.publish(new Topic("payments"), new PaymentSuccessfulEvent(paymentRef));

        onlineOrder = repository.findByRef(onlineOrderRef);
        assertThat(onlineOrder.isPaid()).isTrue();
    }
}
