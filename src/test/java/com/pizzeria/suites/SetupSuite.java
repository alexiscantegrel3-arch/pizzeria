package com.pizzeria.suites;

import com.pizzeria.commandes.*;
import com.pizzeria.infrastructure.domain.valuetypes.MontantTests;
import com.pizzeria.infrastructure.evenements.adaptateurs.JounalDesEvenementsEnCoursTests;
import com.pizzeria.paiements.ServicePaymentDefautIntegrationTests;
import com.pizzeria.paiements.ServicePaymentDefautTests;
import com.pizzeria.paiements.DepotEvenementsPaiementEnCoursDeTraitementTests;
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
        ServicePaymentDefautIntegrationTests.class,
        ServicePaymentDefautTests.class,
        DepotEvenementsPaiementEnCoursDeTraitementTests.class,
        PaiementTests.class
})
public class SetupSuite {
}
