package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.repository.ports.Aggregat;
import com.pizzeria.infrastructure.repository.ports.EtatAggregat;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import lombok.Builder;
import lombok.NonNull;
import lombok.Singular;
import lombok.Value;
import lombok.experimental.NonFinal;

import java.util.List;
import java.util.function.BiFunction;

@Value
public final class CommandeCuisine implements Aggregat {
    ReferenceCommandeCuisine ref;
    ReferenceCommandeEnLigne onlineOrderRef;
    List<Pizza> pizzas;
    JournalDesEvenements journalDesEvenements;
    @NonFinal
    Etat etat;

    @Builder
    private CommandeCuisine(@NonNull ReferenceCommandeCuisine ref, @NonNull ReferenceCommandeEnLigne onlineOrderRef, @Singular List<Pizza> pizzas, @NonNull JournalDesEvenements journalDesEvenements) {
        this.ref = ref;
        this.onlineOrderRef = onlineOrderRef;
        this.pizzas = pizzas;
        this.journalDesEvenements = journalDesEvenements;

        this.etat = Etat.NOUVELLE;
    }

    /**
     * Private no-args ctor to support reflection ONLY.
     */
    @SuppressWarnings("unused")
    private CommandeCuisine() {
        this.ref = null;
        this.onlineOrderRef = null;
        this.pizzas = null;
        this.journalDesEvenements = null;
    }

    public boolean estNouvelle() {
        return false;
    }

    void commencerPreparation() {
    }

    boolean estEnPreparation() {
        return false;
    }

    void commencerCuisson() {
    }

    boolean estEnCuisson() {
        return false;
    }

    void commencerAssemblage() {
    }

    boolean hasStartedAssembly() {
        return false;
    }

    void terminerAssemblage() {
    }

    boolean aTermineAssemblage() {
        return false;
    }

    @Override
    public CommandeCuisine identite() {
        return null;
    }

    @Override
    public BiFunction<CommandeCuisine, EvenementCommandeCuisine, CommandeCuisine> accumulatorFunction() {
        return new Accumulator();
    }

    @Override
    public EtatCommande etat() {
        return null;
    }

    enum Etat {
        NOUVELLE,
        EN_PREPARATION,
        EN_CUISSON,
        EN_ASSEMBLAGE,
        ASSEMBLEE
    }

    private static class Accumulator implements BiFunction<CommandeCuisine, EvenementCommandeCuisine, CommandeCuisine> {

        @Override
        public CommandeCuisine apply(CommandeCuisine commandeCuisine, EvenementCommandeCuisine evenementCommandeCuisine) {
            return null;
        }

    }

    /*
     * Pizza Value Object for OnlineOrder Details Only
     */
    @Value
    public static final class Pizza {
        Taille taille;

        @Builder
        private Pizza(@NonNull CommandeCuisine.Pizza.Taille taille) {
            this.taille = taille;
        }

        public enum Taille {
            PETITE, MOYENNE, GRANDE
        }
    }

    @Value
    static class EtatCommande implements EtatAggregat {
    }
}
