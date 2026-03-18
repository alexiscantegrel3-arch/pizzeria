package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.repository.ports.Agregat;
import com.pizzeria.infrastructure.repository.ports.EtatAgregat;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.Value;
import lombok.experimental.NonFinal;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.function.BiFunction;

@Value
@EqualsAndHashCode(callSuper = false, of = {"ref","referenceCommandeCuisine","size","etat"})
@AggregateRoot
public final class Pizza implements Agregat {
    @Identity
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
                .size(Size.IDENTITE)
                .journalDesEvenements(JournalDesEvenements.IDENTITY)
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
        return new EtatPizza(ref,referenceCommandeCuisine,size,etat);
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
            if(evenementPizza instanceof EvenementPizzaAjoutee) {
                EvenementPizzaAjoutee event = (EvenementPizzaAjoutee) evenementPizza;
                return Pizza.builder()
                        .ref(event.getState().ref)
                        .referenceCommandeCuisine(event.getState().getReferenceCommandeCuisine())
                        .journalDesEvenements(JournalDesEvenements.IDENTITY)
                        .size(event.getState().getSize())
                        .build();
            }else if (evenementPizza instanceof EvenementPizzaCuissonCommencee){
                    pizza.etat = Etat.EN_CUISSON;
                    return pizza;
            }else if (evenementPizza instanceof EvenementPizzaCuissonFinie){
                pizza.etat = Etat.CUITE;
                return pizza;
            } else if (evenementPizza instanceof EvenementPizzaDressageCommencee) {
                pizza.etat = Etat.EN_PREPARATION;
                return pizza;
            }else if(evenementPizza instanceof EvenementPizzaDressageFinie){
                pizza.etat = Etat.DRESSEE;
                return pizza;
            }
            throw new IllegalStateException("Pizza inconnue");
        }
    }

    @Value
    static class EtatPizza implements EtatAgregat {
        ReferencePizza ref;
        ReferenceCommandeCuisine referenceCommandeCuisine;
        Size size;
        Etat etat;
    }
}
