package com.pizzeria.suites;

import com.pizzeria.cuisine.*;
import com.pizzeria.livraison.*;
import org.junit.platform.suite.api.IncludeTags;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/**
 * @author Matt Stine
 */
@Suite
@SelectClasses({
		CommandeCuisineTests.class,
		PizzaTests.class,
		DepotEvenementsCommandeCuisineEnCoursDeTraitementTests.class,
		DepotEvenementPizzaEnCoursDeTraitementTests.class,
		ServiceCuisineDefautTests.class,
		ServiceCuisineDefautIntegrationTests.class,
		DepotEvenementsCommandeCuisineEnCoursDeTraitementIntegrationTests.class,
		DepotEvenementPizzaEnCoursDeTraitementIntegrationTests.class,
		DeliveryOrderTests.class,
		DefaultDeliveryServiceIntegrationTests.class,
		DefaultDeliveryServiceTests.class,
		DepotEvenementCommandeLivraisonEnCoursDeTraitementIntegrationTests.class,
		DepotEvenementCommandeLivraisonEnCoursDeTraitementTests.class
})
@IncludeTags({
		"Lab1Tests",
		"Lab2Tests",
		"Lab3Tests",
		"Lab4Tests",
		"Lab5Tests",
		"Lab6Tests",
		"Lab7Tests"
})
public class Lab7Suite {
}
