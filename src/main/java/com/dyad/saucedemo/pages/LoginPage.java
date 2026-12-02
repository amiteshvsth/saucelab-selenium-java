package com.dyad.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME_FIELD = By.id("user-name");
    private static final By PASSWORD_FIELD = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-button");
    private static final By ERROR_MESSAGE = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /** Submits the credentials and stays on the login page, whatever the outcome. */
    public LoginPage attemptLogin(String userName, String password) {
        log.info("Logging in as '{}'", userName);
        type(USERNAME_FIELD, userName);
        type(PASSWORD_FIELD, password);
        click(LOGIN_BUTTON);
        return this;
    }

    /** Logs in with valid credentials and returns the inventory page once it has loaded. */
    public InventoryPage login(String userName, String password) {
        attemptLogin(userName, password);
        return new InventoryPage(driver).waitUntilLoaded();
    }

    public String getErrorMessage() {
        return textOf(ERROR_MESSAGE);
    }
}
