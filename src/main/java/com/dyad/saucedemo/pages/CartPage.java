package com.dyad.saucedemo.pages;

import com.dyad.saucedemo.models.Product;
import com.dyad.saucedemo.utils.PriceParser;
import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage extends BasePage {

    private static final By PAGE_TITLE = By.className("title");
    private static final By CART_ITEM = By.className("cart_item");
    private static final By ITEM_NAME = By.className("inventory_item_name");
    private static final By ITEM_PRICE = By.className("inventory_item_price");
    private static final By CHECKOUT_BUTTON = By.id("checkout");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage waitUntilLoaded() {
        waitForUrlContaining("cart.html");
        waitForVisible(PAGE_TITLE);
        return this;
    }

    public List<Product> getCartProducts() {
        List<Product> products = driver.findElements(CART_ITEM).stream()
                .map(item -> new Product(
                        item.findElement(ITEM_NAME).getText().trim(),
                        PriceParser.parse(item.findElement(ITEM_PRICE).getText())))
                .toList();
        log.info("Products in the cart: {}", products);
        return products;
    }

    /** The cart page shows no total, so the total is the sum of the line item prices. */
    public BigDecimal getCartTotal() {
        BigDecimal total = getCartProducts().stream()
                .map(Product::price)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        log.info("Cart total: ${}", total);
        return total;
    }

    public CheckoutInformationPage proceedToCheckout() {
        log.info("Proceeding to checkout");
        click(CHECKOUT_BUTTON);
        return new CheckoutInformationPage(driver).waitUntilLoaded();
    }
}
