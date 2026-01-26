package com.pizzeria.infrastructure.evenements.adaptateurs;

import com.pizzeria.infrastructure.evenements.ports.Evenement;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import lombok.Value;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Matt Stine
 */
@DisplayName("The in-process event log")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class JounalDesEvenementsEnCoursTests {
    private JounalDesEvenementsEnCours eventLog;

    @BeforeEach
    public void setUp() {
        this.eventLog = JounalDesEvenementsEnCours.instance();
    }

    @AfterEach
    public void tearDown() {
        this.eventLog.purgeSubscribers();
        this.eventLog.purgeEvents();
    }

    @Test
    public void should_add_subscribers() {
        Theme theme = new Theme("some-topic");
        eventLog.souscrire(theme, System.out::println);

        assertThat(eventLog.getNumberOfSubscribers(theme)).isEqualTo(1);
    }


    @Test
    public void should_invoke_subscribers_on_publish() {
        VerifiableEventHandler handler = VerifiableEventHandler.of(e -> {
        });

        Theme theme = new Theme("some-topic");
        eventLog.souscrire(theme, handler);
        eventLog.publier(theme, new Evenement() {
        });

        assertThat(handler.isInvoked()).isTrue();
    }

    @Test
    public void should_append_to_a_topic_on_publish() {
        Theme theme = new Theme("some-topic");
        TestEvenement testEvent = new TestEvenement();
        eventLog.publier(theme, testEvent);
        assertThat(eventLog.eventsBy(theme)).contains(testEvent);
    }

    @Value
    private static class TestEvenement implements Evenement {
    }
}
