package com.pizzeria.commandes;

import com.pizzeria.infrastructure.domain.valuetypes.Montant;
import lombok.Builder;
import lombok.NonNull;
import lombok.Value;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * @author Matt Stine
 */
@Value
@ValueObject
public final class Pizza {

    Size size;

    @SuppressWarnings("unused")
    @Builder
    private Pizza(@NonNull Size size) {
        this.size = size;
    }

    Montant calculatePrice() {
        return size.getPrice();
    }

    public enum Size {
        MEDIUM(Montant.of(6, 0));

        final Montant price;

        Size(Montant price) {
            this.price = price;
        }

        public Montant getPrice() {
            return price;
        }
    }
}
