package com.pizzeria.suites;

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
		PizzaTests.class
})
@IncludeTags({
		"Lab1Tests",
		"Lab2Tests"
})
public class Lab2Suite {
}
