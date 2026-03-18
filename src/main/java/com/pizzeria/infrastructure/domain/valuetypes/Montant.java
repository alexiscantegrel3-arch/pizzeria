package com.pizzeria.infrastructure.domain.valuetypes;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * @author Matt Stine
 */
@Value
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@ValueObject
public final class Montant {
    public static Montant IDENTITY = Montant.of(0, 0);
    int euros;
    int centimes;

    public static Montant of(int euros, int centimes) {
        if (euros < 0) {
            throw new IllegalArgumentException("Le montant en euros doit être positif");
        }

        if (centimes < 0) {
            throw new IllegalArgumentException("Le montant en centimes doit être positif");
        }

        if (centimes > 99) {
            throw new IllegalArgumentException("Le montant en centimes ne doit pas dépasser 99");
        }

        return new Montant(euros, centimes);
    }

    public Montant plus(Montant montant) {
        int centsTotal = this.centimes + montant.centimes;

        if (centsTotal / 100 == 1) {
            return new Montant(this.euros + montant.euros + 1, centsTotal % 100);
        }

        return new Montant(this.euros + montant.euros,
                centsTotal);
    }
}
