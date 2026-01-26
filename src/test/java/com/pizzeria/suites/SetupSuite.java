package com.pizzeria.suites;

import com.pizzeria.commandes.*;
import com.pizzeria.infrastructure.domain.valuetypes.AmountTests;
import com.pizzeria.infrastructure.events.adapters.InProcessEventLogTests;
import com.mattstine.dddworkshop.pizzashop.commandes.*;
import com.pizzeria.paiements.DefaultPaymentServiceIntegrationTests;
import com.pizzeria.paiements.DefaultPaymentServiceTests;
import com.pizzeria.paiements.InProcessEventSourcedPaymentRepositoryTests;
import com.pizzeria.paiements.PaymentTests;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
        AmountTests.class,
        InProcessEventLogTests.class,
        DefaultOrderingServiceIntegrationTests.class,
        DefaultOrderingServiceTests.class,
        InProcessEventSourcedOnlineOrderRepositoryTests.class,
        InProcessEventSourcedOnlineOrderRepositoryIntegrationTests.class,
        OnlineOrderTests.class,
        PizzaTests.class,
        DefaultPaymentServiceIntegrationTests.class,
        DefaultPaymentServiceTests.class,
        InProcessEventSourcedPaymentRepositoryTests.class,
        PaymentTests.class
})
public class SetupSuite {
}
