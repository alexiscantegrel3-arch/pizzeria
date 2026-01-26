package com.pizzeria.infrastructure.repository.adapters;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.infrastructure.repository.ports.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.function.BiFunction;

/**
 * Dépôt d'événements en cours de traitement
 *
 * @author Matt Stine
 */
@SuppressWarnings({"unchecked", "unused"})
public abstract class DepotEvenementsEnCoursDeTraitement<K extends Reference, T extends Aggregat, S extends EtatAggregat, U extends EvenementAggregat, V extends DepotAjouterEvenement> implements Depot<K, T, S, U, V> {
    private final JournalDesEvenements journalDesEvenements;
    private final Class<K> refClass;
    private final Class<T> aggregateClass;
    private final Class<S> aggregateStateClass;
    private final Class<V> addEventClass;
    private final Theme theme;

    protected DepotEvenementsEnCoursDeTraitement(JournalDesEvenements journalDesEvenements,
                                                 Class<K> refClass,
                                                 Class<T> aggregateClass,
                                                 Class<S> aggregateStateClass,
                                                 Class<V> addEventClass,
                                                 Theme theme) {
        this.journalDesEvenements = journalDesEvenements;
        this.refClass = refClass;
        this.aggregateClass = aggregateClass;
        this.aggregateStateClass = aggregateStateClass;
        this.addEventClass = addEventClass;
        this.theme = theme;
    }

    @Override
    public final K nextIdentity() {
        try {
            Constructor ctor = refClass.getConstructor();
            return (K) ctor.newInstance();
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            throw new IllegalStateException("Cannot instantiate nextIdentity of type: " + refClass.getName());
        }
    }

    @Override
    public final void add(T aggregateInstance) {
        V addEvent;

        try {
            Constructor<V> constructor = addEventClass.getDeclaredConstructor(refClass, aggregateStateClass);
            constructor.setAccessible(true);
            addEvent = constructor.newInstance(aggregateInstance.getRef(), aggregateInstance.etat());
        } catch (NoSuchMethodException | IllegalAccessException | InstantiationException | InvocationTargetException e) {
            throw new IllegalStateException("Cannot instantiate add event of type: " + addEventClass.getName());
        }

        journalDesEvenements.publier(theme, addEvent);
    }

    @Override
    public final T findByRef(K ref) {
        return journalDesEvenements.eventsBy(theme)
                .stream()
                .map(e -> (U) e)
                .filter(e -> ref.equals(e.getRef()))
                .reduce(retrieveIdentityValue(),
                        retrieveAccumulatorFunction(),
                        (t, t2) -> null);
    }

    private BiFunction<T, U, T> retrieveAccumulatorFunction() {
        BiFunction<T, U, T> accumulatorFunction;
        try {
            Constructor ctor = aggregateClass.getDeclaredConstructor();
            ctor.setAccessible(true);
            T aggregateInstance = (T) ctor.newInstance();
            Method accumulatorFunctionMethod = aggregateClass.getMethod("accumulatorFunction");
            accumulatorFunction = (BiFunction<T, U, T>) accumulatorFunctionMethod.invoke(aggregateInstance);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Cannot execute method: " + aggregateClass.getName() + ".accumulatorFunction", e);
        } catch (InstantiationException e) {
            throw new IllegalStateException("Cannot instantiate class: " + aggregateClass.getName(), e);
        }
        return accumulatorFunction;
    }

    private T retrieveIdentityValue() {
        T identity;
        try {
            Constructor ctor = aggregateClass.getDeclaredConstructor();
            ctor.setAccessible(true);
            T aggregateInstance = (T) ctor.newInstance();
            Method identityMethod = aggregateClass.getMethod("identite");
            identity = (T) identityMethod.invoke(aggregateInstance);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Cannot execute method: " + aggregateClass.getName() + ".identity", e);
        } catch (InstantiationException e) {
            throw new IllegalStateException("Cannot instantiate class: " + aggregateClass.getName(), e);
        }
        return identity;
    }
}
