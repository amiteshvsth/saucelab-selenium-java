package com.dyad.saucedemo.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converts price text shown on the page, such as "$29.99" or "Item total: $57.98",
 * into exact BigDecimal values so money is never compared as floating point.
 * Amounts are rounded to cents because the site can render floating point noise,
 * for example "$57.980000000000004" for an item total of 57.98.
 */
public final class PriceParser {

    private static final int MONEY_SCALE = 2;
    private static final Pattern AMOUNT = Pattern.compile("\\$(\\d+(?:,\\d{3})*(?:\\.\\d+)?)");

    private PriceParser() {
    }

    public static BigDecimal parse(String text) {
        Matcher matcher = AMOUNT.matcher(text);
        if (!matcher.find()) {
            throw new IllegalArgumentException("No price found in text: '" + text + "'");
        }
        return new BigDecimal(matcher.group(1).replace(",", "")).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
