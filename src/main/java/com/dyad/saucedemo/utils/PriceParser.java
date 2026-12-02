package com.dyad.saucedemo.utils;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converts price text shown on the page, such as "$29.99" or "Item total: $57.98",
 * into exact BigDecimal values so money is never compared as floating point.
 */
public final class PriceParser {

    private static final Pattern AMOUNT = Pattern.compile("\\$(\\d+(?:,\\d{3})*(?:\\.\\d+)?)");

    private PriceParser() {
    }

    public static BigDecimal parse(String text) {
        Matcher matcher = AMOUNT.matcher(text);
        if (!matcher.find()) {
            throw new IllegalArgumentException("No price found in text: '" + text + "'");
        }
        return new BigDecimal(matcher.group(1).replace(",", ""));
    }
}
