package com.pizzeria.setup;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.management.ConstructorParameters;

import static org.assertj.core.api.Assertions.assertThat;

public class HelloWorldTest {

    @Test
    @Tag("FirstSubmissionTest")
    public void helloLabSubmission() {
        HelloWorld helloWorld = new HelloWorld("It works!");

        assertThat(helloWorld.getMessage()).isEqualTo("It works!");
    }

    @Value
    private class HelloWorld {
        String message;
    }

}
