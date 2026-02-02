package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.adaptateurs.JounalDesEvenementsEnCours;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("The integrated in-process event-sourced kitchen order repository")
@DisplayNameGeneration(DisplayNameGenerator.IndicativeSentences.class)
@IndicativeSentencesGeneration(separator = " ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
public class DepotEvenementsCommandeCuisineEnCoursDeTraitementIntegrationTests {

    private DepotCommandeCuisine repository;
    private JounalDesEvenementsEnCours eventLog;
    private CommandeCuisine kitchenOrder;
    private ReferenceCommandeEnLigne onlineOrderRef;

    @BeforeEach
    public void setUp() {
        eventLog = JounalDesEvenementsEnCours.instance();
        repository = new DepotEvenementsCommandeCuisineEnCoursDeTraitement(eventLog,
                new Theme("commandes-cuisine"));
        ReferenceCommandeCuisine ref = repository.nextIdentity();
        onlineOrderRef = new ReferenceCommandeEnLigne();
        kitchenOrder = CommandeCuisine.builder()
                .ref(ref)
                .onlineOrderRef(onlineOrderRef)
                .pizza(CommandeCuisine.Pizza.builder().taille(CommandeCuisine.Pizza.Taille.MOYENNE).build())
                .journalDesEvenements(eventLog)
                .build();
    }

    @AfterEach
    public void tearDown() {
        this.eventLog.purgeSubscribers();
        this.eventLog.purgeEvents();
    }

    @Test
    @Tag("Lab5Tests")
    public void should_hydrate_a_kitchen_order_when_found_by_its_online_order_reference() {
        repository.add(kitchenOrder);

        assertThat(repository.rechercheParReferenceDeCommandeEnLigne(onlineOrderRef)).isEqualTo(kitchenOrder);
    }

}
