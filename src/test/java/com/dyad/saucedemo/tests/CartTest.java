package com.dyad.saucedemo.tests;

import com.dyad.saucedemo.base.BaseTest;
import com.dyad.saucedemo.config.ConfigReader;
import com.dyad.saucedemo.models.Product;
import com.dyad.saucedemo.pages.CartPage;
import com.dyad.saucedemo.pages.InventoryPage;
import com.dyad.saucedemo.pages.LoginPage;
import java.math.BigDecimal;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

public class CartTest extends BaseTest {

    @Test(description = "Cart holds the highest and lowest priced products and its total is their sum")
    public void cartTotalEqualsSumOfHighestAndLowestPricedProducts() {
        InventoryPage inventoryPage = new LoginPage(driver())
                .login(ConfigReader.userName(), ConfigReader.userPassword());

        Product highest = inventoryPage.getHighestPricedProduct();
        Product lowest = inventoryPage.getLowestPricedProduct();
        Assert.assertNotEquals(highest.name(), lowest.name(),
                "Highest and lowest priced product must be different products");

        inventoryPage.addToCart(highest).addToCart(lowest);
        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 2, "Cart badge should show both products");

        CartPage cartPage = inventoryPage.openCart();
        List<Product> cartProducts = cartPage.getCartProducts();
        Assert.assertEqualsNoOrder(cartProducts.toArray(), List.of(highest, lowest).toArray(),
                "Cart should contain exactly the highest and lowest priced products");

        BigDecimal expectedTotal = highest.price().add(lowest.price());
        Assert.assertEquals(cartPage.getCartTotal(), expectedTotal,
                "Cart total should equal the sum of the highest and lowest priced products");
    }
}
