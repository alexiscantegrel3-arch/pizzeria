package com.pizzeria.commandes;

import com.pizzeria.infrastructure.domain.valuetypes.Montant;
import com.pizzeria.infrastructure.evenements.adaptateurs.JounalDesEvenementsEnCours;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.infrastructure.repository.ports.Agregat;
import com.pizzeria.infrastructure.repository.ports.EtatAgregat;
import com.pizzeria.paiements.ReferencePaiement;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.Value;
import lombok.experimental.NonFinal;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * @author Matt Stine
 */
@SuppressWarnings("DefaultAnnotationParam")
@Value
@EqualsAndHashCode(callSuper = false, of = {"type", "pizzas", "etat", "paymentRef"})
@AggregateRoot
public final class CommandeEnLigne implements Agregat {
    Type type;
    JournalDesEvenements journalDesEvenements;
    @Identity
    ReferenceCommandeEnLigne ref;
    List<Pizza> pizzas;
    @NonFinal
    Etat etat;
    @NonFinal
    ReferencePaiement paymentRef;

    @Builder
    private CommandeEnLigne(@NonNull Type type, @NonNull JournalDesEvenements journalDesEvenements, @NonNull ReferenceCommandeEnLigne ref) {
        this.type = type;
        this.journalDesEvenements = journalDesEvenements;
        this.ref = ref;
        this.pizzas = new ArrayList<>();

        this.etat = Etat.NOUVELLE;
    }

    /**
     * Private no-args ctor to support reflection ONLY.
     */
    @SuppressWarnings("unused")
    private CommandeEnLigne() {
        this.type = null;
        this.ref = null;
        this.pizzas = null;
        this.journalDesEvenements = null;
    }

    boolean isPickupOrder() {
        return this.type == Type.RETRAIT;
    }

    boolean isDeliveryOrder() {
        return this.type == Type.LIVRAISON;
    }

    public boolean isNew() {
        return etat == Etat.NOUVELLE;
    }

    boolean isSubmitted() {
        return this.etat == Etat.SOUMISE;
    }

    boolean isPaid() {
        return etat == Etat.PAYEE;
    }

    public void addPizza(Pizza pizza) {
        if (this.etat != Etat.NOUVELLE) {
            throw new IllegalStateException("Can only add Pizza to NEW OnlineOrder");
        }

        /*
         * condition only occurs if reflection supporting
         * private no-args constructor is used
         */
        assert this.pizzas != null;
        this.pizzas.add(pizza);

        /*
         * condition only occurs if reflection supporting
         * private no-args constructor is used
         */
        assert journalDesEvenements != null;
        journalDesEvenements.publier(new Theme("commandes"), new EvenementPizzaAjoutee(ref, pizza));
    }

    void submit() {
        if (this.etat != Etat.NOUVELLE) {
            throw new IllegalStateException("Can only submit NEW OnlineOrder");
        }

        /*
         * condition only occurs if reflection supporting
         * private no-args constructor is used
         */
        assert this.pizzas != null;
        if (this.pizzas.isEmpty()) {
            throw new IllegalStateException("Cannot submit OnlineOrder without at least one Pizza");
        }

        this.etat = Etat.SOUMISE;

        /*
         * condition only occurs if reflection supporting
         * private no-args constructor is used
         */
        assert journalDesEvenements != null;
        journalDesEvenements.publier(new Theme("commandes"), new EvenementCommandeEnLigneSoumise(ref));
    }

    void assignPaymentRef(ReferencePaiement paymentRef) {
        this.paymentRef = paymentRef;

        /*
         * condition only occurs if reflection supporting
         * private no-args constructor is used
         */
        assert journalDesEvenements != null;
        journalDesEvenements.publier(new Theme("commandes"), new EvenementReferencePaiementAffectee(ref, paymentRef));
    }

    Montant calculatePrice() {
        /*
         * condition only occurs if reflection supporting
         * private no-args constructor is used
         */
        assert this.pizzas != null;
        return this.pizzas.stream()
                .map(Pizza::calculatePrice)
                .reduce(Montant.of(0, 0), Montant::plus);
    }

    void markPaid() {
        if (this.etat != Etat.SOUMISE) {
            throw new IllegalStateException("Can only mark SUBMITTED OnlineOrder as Paid");
        }

        this.etat = Etat.PAYEE;

        /*
         * condition only occurs if reflection supporting
         * private no-args constructor is used
         */
        assert journalDesEvenements != null;
        journalDesEvenements.publier(new Theme("commandes"), new EvenementCommandeEnLignePayee(ref));
    }

    @Override
    public CommandeEnLigne identite() {
        return CommandeEnLigne.builder()
                .journalDesEvenements(JournalDesEvenements.IDENTITY)
                .ref(ReferenceCommandeEnLigne.IDENTITY)
                .type(Type.IDENTITE)
                .build();
    }

    @Override
    public BiFunction<CommandeEnLigne, EvenementCommandeEnLigne, CommandeEnLigne> fonctionAccumulateur() {
        return new Accumulateur();
    }

    @Override
    public EtatCommande etat() {
        return new EtatCommande(ref, etat, type);
    }

    enum Etat {
        NOUVELLE, SOUMISE, PAYEE
    }

    public enum Type {
        IDENTITE, LIVRAISON, RETRAIT
    }

    private static class Accumulateur implements BiFunction<CommandeEnLigne, EvenementCommandeEnLigne, CommandeEnLigne> {

        @Override
        public CommandeEnLigne apply(CommandeEnLigne commandeEnLigne, EvenementCommandeEnLigne evenementCommandeEnLigne) {
            if (evenementCommandeEnLigne instanceof EvenementCommandeEnLigneAjoutee) {
                EvenementCommandeEnLigneAjoutee oae = (EvenementCommandeEnLigneAjoutee) evenementCommandeEnLigne;
                EtatCommande etatCommande = oae.getEtatCommande();
                return CommandeEnLigne.builder()
                        .journalDesEvenements(JounalDesEvenementsEnCours.instance())
                        .ref(etatCommande.getReferenceCommandeEnLigne())
                        .type(etatCommande.getType())
                        .build();
            } else if (evenementCommandeEnLigne instanceof EvenementPizzaAjoutee) {
                EvenementPizzaAjoutee pae = (EvenementPizzaAjoutee) evenementCommandeEnLigne;

                /*
                 * condition only occurs if reflection supporting
                 * private no-args constructor is used
                 */
                assert commandeEnLigne.pizzas != null;
                commandeEnLigne.pizzas.add(pae.getPizza());

                return commandeEnLigne;
            } else if (evenementCommandeEnLigne instanceof EvenementCommandeEnLigneSoumise) {
                commandeEnLigne.etat = Etat.SOUMISE;
                return commandeEnLigne;
            } else if (evenementCommandeEnLigne instanceof EvenementReferencePaiementAffectee) {
                @SuppressWarnings("SpellCheckingInspection")
                EvenementReferencePaiementAffectee prae = (EvenementReferencePaiementAffectee) evenementCommandeEnLigne;
                commandeEnLigne.paymentRef = prae.getPaymentRef();
                return commandeEnLigne;
            } else if (evenementCommandeEnLigne instanceof EvenementCommandeEnLignePayee) {
                commandeEnLigne.etat = Etat.PAYEE;
                return commandeEnLigne;
            }
            throw new IllegalStateException("Unknown OnlineOrderEvent");
        }
    }

    @Value
    static class EtatCommande implements EtatAgregat {
        ReferenceCommandeEnLigne referenceCommandeEnLigne;
        Etat etat;
        Type type;
    }
}
