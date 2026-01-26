package com.pizzeria.suites;

import com.pizzeria.commandes.*;
import com.pizzeria.infrastructure.domain.valuetypes.MontantTests;
import com.pizzeria.infrastructure.evenements.adaptateurs.JounalDesEvenementsEnCoursTests;
import com.pizzeria.paiements.DefaultPaymentServiceIntegrationTests;
import com.pizzeria.paiements.DefaultPaymentServiceTests;
import com.pizzeria.paiements.InProcessEventSourcedPaymentRepositoryTests;
import com.pizzeria.paiements.PaiementTests;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
        MontantTests.class,
        JounalDesEvenementsEnCoursTests.class,
        DefaultOrderingServiceIntegrationTests.class,
        DefaultOrderingServiceTests.class,
        InProcessEventSourcedOnlineOrderRepositoryTests.class,
        InProcessEventSourcedOnlineOrderRepositoryIntegrationTests.class,
        CommandeEnLigneTests.class,
        PizzaTests.class,
        DefaultPaymentServiceIntegrationTests.class,
        DefaultPaymentServiceTests.class,
        InProcessEventSourcedPaymentRepositoryTests.class,
        PaiementTests.class
})
public class SetupSuite {
}
