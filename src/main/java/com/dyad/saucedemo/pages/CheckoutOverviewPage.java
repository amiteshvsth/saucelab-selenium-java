package com.dyad.saucedemo.pages;

import com.dyad.saucedemo.models.OrderSummary;
import com.dyad.saucedemo.models.Product;
import com.dyad.saucedemo.utils.PriceParser;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutOverviewPage extends BasePage {

    private static final By CART_ITEM = By.className("cart_item");
    private static final By ITEM_NAME = By.className("inventory_item_name");
    private static final By ITEM_PRICE = By.className("inventory_item_price");
    private static final By ITEM_TOTAL_LABEL = By.className("summary_subtotal_label");
    private static final By TAX_LABEL = By.className("summary_tax_label");
    private static final By TOTAL_LABEL = By.className("summary_total_label");
    private static final By FINISH_BUTTON = By.id("finish");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutOverviewPage waitUntilLoaded() {
        waitForUrlContaining("checkout-step-two.html");
        waitForVisible(TOTAL_LABEL);
        return this;
    }

    public OrderSummary getOrderSummary() {
        List<Product> products = waitForAllVisible(CART_ITEM).stream()
                .map(item -> new Product(
                        item.findElement(ITEM_NAME).getText().trim(),
                        PriceParser.parse(item.findElement(ITEM_PRICE).getText())))
                .toList();
        OrderSummary summary = new OrderSummary(
                products,
                PriceParser.parse(textOf(ITEM_TOTAL_LABEL)),
                PriceParser.parse(textOf(TAX_LABEL)),
                PriceParser.parse(textOf(TOTAL_LABEL)));
        log.info("Order summary: {}", summary);
        return summary;
    }

    public CheckoutCompletePage finishOrder() {
        log.info("Finishing the order");
        click(FINISH_BUTTON);
        return new CheckoutCompletePage(driver).waitUntilLoaded();
    }
}
