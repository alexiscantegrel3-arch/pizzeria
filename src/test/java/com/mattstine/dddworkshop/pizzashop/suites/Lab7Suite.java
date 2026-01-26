package com.mattstine.dddworkshop.pizzashop.suites;

import com.mattstine.dddworkshop.pizzashop.delivery.*;
import com.mattstine.dddworkshop.pizzashop.kitchen.*;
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
		InProcessEventSourcedKitchenOrderRepositoryTests.class,
		InProcessEventSourcedPizzaRepositoryTests.class,
		DefaultKitchenServiceTests.class,
		DefaultKitchenServiceIntegrationTests.class,
		InProcessEventSourcedKitchenOrderRepositoryIntegrationTests.class,
		InProcessEventSourcedPizzaRepositoryIntegrationTests.class,
		DeliveryOrderTests.class,
		DefaultDeliveryServiceIntegrationTests.class,
		DefaultDeliveryServiceTests.class,
		InProcessEventSourcedDeliveryOrderRepositoryIntegrationTests.class,
		InProcessEventSourcedDeliveryOrderRepositoryTests.class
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
