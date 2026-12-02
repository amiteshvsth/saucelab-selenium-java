package com.dyad.saucedemo.tests;

import com.dyad.saucedemo.base.BaseTest;
import com.dyad.saucedemo.config.ConfigReader;
import com.dyad.saucedemo.models.OrderSummary;
import com.dyad.saucedemo.models.Product;
import com.dyad.saucedemo.pages.CartPage;
import com.dyad.saucedemo.pages.CheckoutCompletePage;
import com.dyad.saucedemo.pages.CheckoutOverviewPage;
import com.dyad.saucedemo.pages.InventoryPage;
import com.dyad.saucedemo.pages.LoginPage;
import com.dyad.saucedemo.reporting.ExtentTestManager;
import com.dyad.saucedemo.utils.InvoicePdfGenerator;
import com.dyad.saucedemo.utils.InvoicePdfReader;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

public class OrderValidationTest extends BaseTest {

    private static final String ORDER_CONFIRMATION_HEADER = "Thank you for your order!";

    @Test(description = "Buy the highest and lowest priced products and validate the cart, billing and order confirmation")
    public void purchaseHighestAndLowestPricedProducts() {
        InventoryPage inventoryPage = new LoginPage(driver())
                .login(ConfigReader.userName(), ConfigReader.userPassword());

        Product highest = inventoryPage.getHighestPricedProduct();
        Product lowest = inventoryPage.getLowestPricedProduct();
        Assert.assertNotEquals(highest.name(), lowest.name(),
                "Highest and lowest priced product must be different products");
        List<Product> expectedProducts = List.of(highest, lowest);
        BigDecimal expectedItemTotal = highest.price().add(lowest.price());
        ExtentTestManager.step("Highest priced product: " + highest + ", lowest priced product: " + lowest);

        inventoryPage.addToCart(highest).addToCart(lowest);
        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 2, "Cart badge should show both products");

        CartPage cartPage = inventoryPage.openCart();
        Assert.assertEqualsNoOrder(cartPage.getCartProducts().toArray(), expectedProducts.toArray(),
                "Cart should contain exactly the highest and lowest priced products");
        Assert.assertEquals(cartPage.getCartTotal(), expectedItemTotal,
                "Cart total should equal the sum of the highest and lowest priced products");
        ExtentTestManager.step("Cart total $" + expectedItemTotal + " equals the sum of the two selected products");

        CheckoutOverviewPage overviewPage = cartPage.proceedToCheckout()
                .submitCustomerInformation(
                        ConfigReader.checkoutFirstName(),
                        ConfigReader.checkoutLastName(),
                        ConfigReader.checkoutPostalCode());
        OrderSummary orderSummary = overviewPage.getOrderSummary();
        Assert.assertEqualsNoOrder(orderSummary.products().toArray(), expectedProducts.toArray(),
                "Checkout overview should list exactly the products added to the cart");
        Assert.assertEquals(orderSummary.itemTotal(), expectedItemTotal,
                "Checkout item total should equal the sum of the highest and lowest priced products");
        Assert.assertEquals(orderSummary.total(), orderSummary.itemTotal().add(orderSummary.tax()),
                "Bill amount should equal item total plus tax");
        ExtentTestManager.step("Checkout bill: item total $" + orderSummary.itemTotal()
                + " + tax $" + orderSummary.tax() + " = $" + orderSummary.total());

        CheckoutCompletePage completePage = overviewPage.finishOrder();
        Assert.assertEquals(completePage.getConfirmationHeader(), ORDER_CONFIRMATION_HEADER,
                "Order completion confirmation was not displayed");
        log.info("Order confirmed: {}", completePage.getConfirmationText());
        ExtentTestManager.step("Order confirmed with message: " + completePage.getConfirmationHeader());

        assertInvoicePdf(orderSummary);
    }

    private void assertInvoicePdf(OrderSummary orderSummary) {
        Path invoice = InvoicePdfGenerator.generate(orderSummary, Path.of(ConfigReader.invoiceOutputDir()));
        Assert.assertTrue(Files.exists(invoice), "Invoice PDF was not created: " + invoice);

        String pdfText = InvoicePdfReader.readText(invoice);
        for (Product product : orderSummary.products()) {
            Assert.assertTrue(pdfText.contains(product.name()),
                    "Invoice PDF should contain product '" + product.name() + "' but contained:\n" + pdfText);
        }
        Assert.assertEquals(InvoicePdfReader.readBillAmount(pdfText), orderSummary.total(),
                "Invoice PDF bill amount should match the total billed at checkout");
        ExtentTestManager.step("Invoice PDF " + invoice.getFileName() + " lists all products and bill amount $"
                + orderSummary.total());
    }
}
