package com.pizzeria.suites;

import com.pizzeria.cuisine.*;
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
		DepotEvenementsCommandeCuisineEnCoursDeTraitementIntegrationTests.class,
		DepotEvenementPizzaEnCoursDeTraitementIntegrationTests.class
})
@IncludeTags({
		"Lab1Tests",
		"Lab2Tests",
		"Lab3Tests",
		"Lab4Tests",
		"Lab5Tests"
})
public class Lab5Suite {
}
