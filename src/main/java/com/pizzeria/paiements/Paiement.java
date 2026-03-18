package com.pizzeria.paiements;

import com.pizzeria.infrastructure.domain.valuetypes.Montant;
import com.pizzeria.infrastructure.evenements.adaptateurs.JounalDesEvenementsEnCours;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.infrastructure.repository.ports.Agregat;
import com.pizzeria.infrastructure.repository.ports.EtatAgregat;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.Value;
import lombok.experimental.NonFinal;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.function.BiFunction;

/**
 * @author Matt Stine
 */
@SuppressWarnings("DefaultAnnotationParam")
@Value
@EqualsAndHashCode(callSuper = false, of = {"montant", "etat", "ref"})
@AggregateRoot
public final class Paiement implements Agregat {
    Montant montant;
    ProcesseurDePaiement processeurDePaiement;
    @Identity
    ReferencePaiement ref;
    JournalDesEvenements journalDesEvenements;
    @NonFinal
    Etat etat;

    @Builder
    private Paiement(@NonNull Montant montant,
                     @NonNull ProcesseurDePaiement processeurDePaiement,
                     @NonNull ReferencePaiement ref,
                     @NonNull JournalDesEvenements journalDesEvenements) {
        this.montant = montant;
        this.processeurDePaiement = processeurDePaiement;
        this.ref = ref;
        this.journalDesEvenements = journalDesEvenements;

        this.etat = Etat.NOUVEAU;
    }

    /**
     * Private no-args ctor to support reflection ONLY.
     */
    @SuppressWarnings("unused")
    private Paiement() {
        this.montant = null;
        this.journalDesEvenements = null;
        this.processeurDePaiement = null;
        this.ref = null;
    }

    public boolean isNew() {
        return etat == Etat.NOUVEAU;
    }

    boolean isRequested() {
        return etat == Etat.DEMANDE;
    }

    boolean isSuccessful() {
        return etat == Etat.REUSSI;
    }

    boolean isFailed() {
        return etat == Etat.ECHOUE;
    }

    void request() {
        if (etat != Etat.NOUVEAU) {
            throw new IllegalStateException("Payment must be NEW to request payment");
        }

        /*
         * condition only occurs if reflection supporting
         * private no-args constructor is used
         */
        assert processeurDePaiement != null;
        processeurDePaiement.request(this);

        etat = Etat.DEMANDE;

        /*
         * condition only occurs if reflection supporting
         * private no-args constructor is used
         */
        assert journalDesEvenements != null;
        journalDesEvenements.publier(new Theme("paiements"), new PaymentRequestedEvent(this.ref));
    }

    void markSuccessful() {
        if (etat != Etat.DEMANDE) {
            throw new IllegalStateException("Payment must be REQUESTED to mark successful");
        }

        etat = Etat.REUSSI;

        /*
         * condition only occurs if reflection supporting
         * private no-args constructor is used
         */
        assert journalDesEvenements != null;
        journalDesEvenements.publier(new Theme("paiements"), new PaymentSuccessfulEvent(ref));
    }

    void markFailed() {
        if (etat != Etat.DEMANDE) {
            throw new IllegalStateException("Payment must be REQUESTED to mark failed");
        }

        etat = Etat.ECHOUE;

        /*
         * condition only occurs if reflection supporting
         * private no-args constructor is used
         */
        assert journalDesEvenements != null;
        journalDesEvenements.publier(new Theme("paiements"), new PaymentFailedEvent(ref));
    }

    @Override
    public Paiement identite() {
        return Paiement.builder()
                .montant(Montant.IDENTITY)
                .journalDesEvenements(JournalDesEvenements.IDENTITY)
                .processeurDePaiement(ProcesseurDePaiement.IDENTITY)
                .ref(ReferencePaiement.IDENTITY)
                .build();
    }

    @Override
    public BiFunction<Paiement, EvenementPaiement, Paiement> fonctionAccumulateur() {
        return new Accumulator();
    }

    @Override
    public PaymentState etat() {
        return new PaymentState(etat, montant, ref);
    }

    public enum Etat {
        NOUVEAU, DEMANDE, REUSSI, ECHOUE
    }

    private static class Accumulator implements BiFunction<Paiement, EvenementPaiement, Paiement> {
        @Override
        public Paiement apply(Paiement paiement, EvenementPaiement evenementPaiement) {
            if (evenementPaiement instanceof PaymentAddedEvent) {
                PaymentAddedEvent pae = (PaymentAddedEvent) evenementPaiement;
                PaymentState paymentState = pae.getPaymentState();
                return Paiement.builder()
                        .montant(paymentState.getMontant())
                        .processeurDePaiement(ProcesseurDePaiementFactice.instance())
                        .ref(paymentState.getRef())
                        .journalDesEvenements(JounalDesEvenementsEnCours.instance())
                        .build();
            } else if (evenementPaiement instanceof PaymentRequestedEvent) {
                paiement.etat = Etat.DEMANDE;
                return paiement;
            } else if (evenementPaiement instanceof PaymentSuccessfulEvent) {
                paiement.etat = Etat.REUSSI;
                return paiement;
            } else if (evenementPaiement instanceof PaymentFailedEvent) {
                paiement.etat = Etat.ECHOUE;
                return paiement;
            }
            throw new IllegalStateException("Unknown PaymentEvent");
        }
    }

    @Value
    static class PaymentState implements EtatAgregat {
        Etat etat;
        Montant montant;
        ReferencePaiement ref;
    }

}
