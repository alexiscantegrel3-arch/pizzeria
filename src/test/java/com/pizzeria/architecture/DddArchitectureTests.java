package com.pizzeria.architecture;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.jmolecules.archunit.JMoleculesDddRules;

@AnalyzeClasses(packages = "com.pizzeria")
class DddArchitectureTests {

    @ArchTest
    ArchRule dddRules = JMoleculesDddRules.all();

}