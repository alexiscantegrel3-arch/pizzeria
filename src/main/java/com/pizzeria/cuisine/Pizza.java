package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.repository.ports.Agregat;
import com.pizzeria.infrastructure.repository.ports.EtatAgregat;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import lombok.Builder;
import lombok.NonNull;
import lombok.Value;
import lombok.experimental.NonFinal;

import java.util.function.BiFunction;

@Value
public final class Pizza implements Agregat {
    ReferencePizza ref;
    ReferenceCommandeCuisine referenceCommandeCuisine;
    Size size;
    JournalDesEvenements journalDesEvenements;
    @NonFinal
    Etat etat;

    @Builder
    private Pizza(@NonNull ReferencePizza ref,
                  @NonNull ReferenceCommandeCuisine referenceCommandeCuisine,
                  @NonNull Size size,
                  @NonNull JournalDesEvenements journalDesEvenements) {
        this.ref = ref;
        this.referenceCommandeCuisine = referenceCommandeCuisine;
        this.size = size;
        this.journalDesEvenements = journalDesEvenements;

        this.etat = Etat.NOUVELLE;
    }

    /**
     * Private no-args ctor to support reflection ONLY.
     */
    @SuppressWarnings("unused")
    private Pizza() {
        this.ref = null;
        this.referenceCommandeCuisine = null;
        this.size = null;
        this.journalDesEvenements = null;
    }

    public boolean estNouvelle() {
        return this.getEtat() == Etat.NOUVELLE;
    }

    void commencerPreparation() {
        if(!this.estNouvelle()){
            throw new IllegalStateException("Une pizza qui n'existe pas ne peut pas être en prépration");
        }
        assert this.journalDesEvenements != null;
        this.journalDesEvenements.publier(new Theme("pizzas"),new EvenementPizzaDressageCommencee(this.ref));
        this.etat = Etat.EN_PREPARATION;
    }

    boolean estEnPreparation() {
        return this.getEtat() == Etat.EN_PREPARATION;
    }

    void terminerPreparation() {
        if(!this.estEnPreparation()){
            throw new IllegalStateException("Une pizza qui n'est pas en préparation ne peut pas être terminée");
        }
        assert this.journalDesEvenements != null;
        this.journalDesEvenements.publier(new Theme("pizzas"),new EvenementPizzaDressageFinie(this.ref));
        this.etat = Etat.DRESSEE;
    }

    boolean aFiniPreparation() {
        return this.getEtat() == Etat.DRESSEE ;
    }

    void commencerCuisson() {
        if(!this.aFiniPreparation()){
            throw new IllegalStateException("Une pizza qui n'a pas fini d'être préparée ne peut pas être cuite");
        }
        assert this.journalDesEvenements != null;
        this.journalDesEvenements.publier(new Theme("pizzas"),new EvenementPizzaCuissonCommencee(this.ref));
        this.etat = Etat.EN_CUISSON;
    }

    boolean estEnCuisson() {
        return this.getEtat() == Etat.EN_CUISSON;
    }

    void terminerCuisson() {
        if(!this.estEnCuisson()){
            throw new IllegalStateException("Une pizza qui n'est pas en cuisson ne peut pas terminer sa cuisson");
        }
        assert this.journalDesEvenements != null;
        this.journalDesEvenements.publier(new Theme("pizzas"),new EvenementPizzaCuissonFinie(this.ref));
        this.etat = Etat.CUITE;
    }

    boolean estCuite() {
        return this.getEtat() == Etat.CUITE;
    }

    @Override
    public Pizza identite() {
        return Pizza.builder()
                .ref(ReferencePizza.IDENTITE)
                .referenceCommandeCuisine(ReferenceCommandeCuisine.IDENTITY)
                .size(Size.IDENTITE).journalDesEvenements(JournalDesEvenements.IDENTITY)
                .build();
    }

    @Override
    public BiFunction<Pizza, EvenementPizza, Pizza> fonctionAccumulateur() {
        return new Accumulateur();
    }

    @Override
    public ReferencePizza getRef() {
        return ref;
    }

    @Override
    public EtatPizza etat() {
        return new EtatPizza(ref,size,etat);
    }

    enum Size {
        IDENTITE, PETITE, MOYENNE, GRANDE
    }

    enum Etat {
        NOUVELLE,
        EN_PREPARATION,
        DRESSEE,
        EN_CUISSON,
        CUITE
    }

    private static class Accumulateur implements BiFunction<Pizza, EvenementPizza, Pizza> {

        @Override
        public Pizza apply(Pizza pizza, EvenementPizza evenementPizza) {
            return null;
        }
    }

    @Value
    static class EtatPizza implements EtatAgregat {
        ReferencePizza ref;
        Size size;
        Etat etat;
    }
}
