package com.dyad.saucedemo.models;

import java.math.BigDecimal;
import java.util.List;

/**
 * The order exactly as the checkout overview page presents it: the ordered products,
 * the item total, the tax and the final amount billed.
 */
public record OrderSummary(List<Product> products, BigDecimal itemTotal, BigDecimal tax, BigDecimal total) {
}
