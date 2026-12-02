package com.dyad.saucedemo.models;

import java.math.BigDecimal;

/**
 * A product as displayed on the store: its name and its price.
 */
public record Product(String name, BigDecimal price) {

    @Override
    public String toString() {
        return name + " ($" + price + ")";
    }
}
