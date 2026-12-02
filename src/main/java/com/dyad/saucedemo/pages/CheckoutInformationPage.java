package com.dyad.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutInformationPage extends BasePage {

    private static final By FIRST_NAME_FIELD = By.id("first-name");
    private static final By LAST_NAME_FIELD = By.id("last-name");
    private static final By POSTAL_CODE_FIELD = By.id("postal-code");
    private static final By CONTINUE_BUTTON = By.id("continue");

    public CheckoutInformationPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutInformationPage waitUntilLoaded() {
        waitForUrlContaining("checkout-step-one.html");
        waitForVisible(FIRST_NAME_FIELD);
        return this;
    }

    public CheckoutOverviewPage submitCustomerInformation(String firstName, String lastName, String postalCode) {
        log.info("Submitting customer information for {} {}", firstName, lastName);
        type(FIRST_NAME_FIELD, firstName);
        type(LAST_NAME_FIELD, lastName);
        type(POSTAL_CODE_FIELD, postalCode);
        click(CONTINUE_BUTTON);
        return new CheckoutOverviewPage(driver).waitUntilLoaded();
    }
}
