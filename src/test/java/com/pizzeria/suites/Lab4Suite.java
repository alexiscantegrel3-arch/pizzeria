package com.pizzeria.suites;

import com.pizzeria.cuisine.DepotEvenementsCommandeCuisineEnCoursDeTraitementTests;
import com.pizzeria.cuisine.DepotEvenementPizzaEnCoursDeTraitementTests;
import com.pizzeria.cuisine.CommandeCuisineTests;
import com.pizzeria.cuisine.PizzaTests;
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
		DepotEvenementPizzaEnCoursDeTraitementTests.class
})
@IncludeTags({
		"Lab1Tests",
		"Lab2Tests",
		"Lab3Tests",
		"Lab4Tests"
})
public class Lab4Suite {
}
