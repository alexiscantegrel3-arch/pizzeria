package com.pizzeria.cuisine;


import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.repository.ports.Agregat;
import com.pizzeria.infrastructure.repository.ports.EtatAgregat;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import com.pizzeria.paiements.PaymentSuccessfulEvent;
import lombok.Builder;
import lombok.NonNull;
import lombok.Singular;
import lombok.Value;
import lombok.experimental.NonFinal;

import java.util.List;
import java.util.function.BiFunction;

@Value
public final class CommandeCuisine implements Agregat {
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
        return this.getEtat() == Etat.NOUVELLE;
    }

    void commencerPreparation() {
        if(!this.estNouvelle()){
            throw new IllegalStateException("Une commande non crée ne peut pas commencer à être préparée");
        }
        this.etat = Etat.EN_PREPARATION;
        assert journalDesEvenements != null;
        journalDesEvenements.publier(new Theme("kitchen_orders"), new EvenementCommandeCuisinePreparationCommencee(ref));
    }

    boolean estEnPreparation() {
        return this.getEtat() == Etat.EN_PREPARATION;
    }

    void commencerCuisson() {
        if(!this.estEnPreparation()){
            throw new IllegalStateException("Une commande ne peut pas commencer à être cuite si elle est pas encore en prépration");
        }
        assert this.journalDesEvenements != null;
        this.journalDesEvenements.publier(new Theme("kitchen_orders"),new EvenementCommandeCuisineCuissonCommencee(this.ref));
        this.etat = Etat.EN_CUISSON;
    }

    boolean estEnCuisson() {
        return this.getEtat() == Etat.EN_CUISSON;
    }

    void commencerAssemblage() {
        if(!this.estEnCuisson()){
            throw new IllegalStateException("Une commande ne peut pas commencer à être assemblée si elle est pas encore en cuisson");
        }
        assert this.journalDesEvenements != null;
        this.journalDesEvenements.publier(new Theme("kitchen_orders"),new EvenementCommandeCuisineAssemblageCommence(this.ref));
        this.etat = Etat.EN_ASSEMBLAGE;
    }

    boolean hasStartedAssembly() {
        return this.getEtat() == Etat.EN_ASSEMBLAGE;
    }

    void terminerAssemblage() {
        if(!this.hasStartedAssembly()){
            throw new IllegalStateException("Une commande ne peut pas commencer avoir ete fini d'etre assemblée si elle est encore en cours d'assemblage");
        }
        assert this.journalDesEvenements != null;
        this.journalDesEvenements.publier(new Theme("kitchen_orders"),new EvenementCommandeCuisineAssemblageFini(this.ref));
        this.etat = Etat.ASSEMBLEE;
    }

    boolean aTermineAssemblage() {
        return this.getEtat() == Etat.ASSEMBLEE;
    }

    @Override
    public CommandeCuisine identite() {
        return null;
    }

    @Override
    public BiFunction<CommandeCuisine, EvenementCommandeCuisine, CommandeCuisine> fonctionAccumulateur() {
        return new Accumulateur();
    }

    @Override
    public EtatCommande etat() {
        return new EtatCommande(etat,onlineOrderRef,ref);
    }

    enum Etat {
        NOUVELLE,
        EN_PREPARATION,
        EN_CUISSON,
        EN_ASSEMBLAGE,
        ASSEMBLEE
    }

    private static class Accumulateur implements BiFunction<CommandeCuisine, EvenementCommandeCuisine, CommandeCuisine> {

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
    static class EtatCommande implements EtatAgregat {
        Etat etat;
        ReferenceCommandeEnLigne refEnLigne;
        ReferenceCommandeCuisine refCuisine;
    }
}
