package com.dyad.saucedemo.pages;

import com.dyad.saucedemo.models.Product;
import com.dyad.saucedemo.utils.PriceParser;
import java.util.Comparator;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class InventoryPage extends BasePage {

    private static final By INVENTORY_LIST = By.className("inventory_list");
    private static final By PAGE_TITLE = By.className("title");
    private static final By INVENTORY_ITEM = By.className("inventory_item");
    private static final By ITEM_NAME = By.className("inventory_item_name");
    private static final By ITEM_PRICE = By.className("inventory_item_price");
    private static final By ITEM_BUTTON = By.cssSelector("button.btn_inventory");
    private static final By CART_LINK = By.className("shopping_cart_link");
    private static final By CART_BADGE = By.className("shopping_cart_badge");
    private static final String REMOVE_BUTTON_TEXT = "Remove";

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public InventoryPage waitUntilLoaded() {
        waitForVisible(INVENTORY_LIST);
        return this;
    }

    public String getPageTitle() {
        return textOf(PAGE_TITLE);
    }

    public List<Product> getAllProducts() {
        List<Product> products = waitForAllVisible(INVENTORY_ITEM).stream()
                .map(item -> new Product(
                        item.findElement(ITEM_NAME).getText().trim(),
                        PriceParser.parse(item.findElement(ITEM_PRICE).getText())))
                .toList();
        log.info("Fetched {} products from the inventory page: {}", products.size(), products);
        return products;
    }

    public Product getHighestPricedProduct() {
        Product highest = getAllProducts().stream()
                .max(Comparator.comparing(Product::price))
                .orElseThrow(() -> new IllegalStateException("No products found on the inventory page"));
        log.info("Highest priced product: {}", highest);
        return highest;
    }

    public Product getLowestPricedProduct() {
        Product lowest = getAllProducts().stream()
                .min(Comparator.comparing(Product::price))
                .orElseThrow(() -> new IllegalStateException("No products found on the inventory page"));
        log.info("Lowest priced product: {}", lowest);
        return lowest;
    }

    public InventoryPage addToCart(Product product) {
        log.info("Adding to cart: {}", product);
        productButton(product.name()).click();
        wait.until(driver -> REMOVE_BUTTON_TEXT.equals(productButton(product.name()).getText().trim()));
        return this;
    }

    public int getCartBadgeCount() {
        List<WebElement> badge = driver.findElements(CART_BADGE);
        return badge.isEmpty() ? 0 : Integer.parseInt(badge.get(0).getText().trim());
    }

    public CartPage openCart() {
        log.info("Opening the cart");
        click(CART_LINK);
        return new CartPage(driver).waitUntilLoaded();
    }

    private WebElement productButton(String productName) {
        return waitForAllVisible(INVENTORY_ITEM).stream()
                .filter(item -> item.findElement(ITEM_NAME).getText().trim().equals(productName))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Product not found on the page: " + productName))
                .findElement(ITEM_BUTTON);
    }
}
