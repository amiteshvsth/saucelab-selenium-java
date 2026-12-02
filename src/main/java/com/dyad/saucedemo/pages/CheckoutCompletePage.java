package com.dyad.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutCompletePage extends BasePage {

    private static final By CONFIRMATION_HEADER = By.className("complete-header");
    private static final By CONFIRMATION_TEXT = By.className("complete-text");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    public CheckoutCompletePage waitUntilLoaded() {
        waitForUrlContaining("checkout-complete.html");
        waitForVisible(CONFIRMATION_HEADER);
        return this;
    }

    public String getConfirmationHeader() {
        return textOf(CONFIRMATION_HEADER);
    }

    public String getConfirmationText() {
        return textOf(CONFIRMATION_TEXT);
    }
}
