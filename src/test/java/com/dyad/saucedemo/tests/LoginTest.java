package com.dyad.saucedemo.tests;

import com.dyad.saucedemo.base.BaseTest;
import com.dyad.saucedemo.config.ConfigReader;
import com.dyad.saucedemo.pages.InventoryPage;
import com.dyad.saucedemo.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test(description = "A valid user lands on the products page after logging in")
    public void validUserCanLogin() {
        InventoryPage inventoryPage = new LoginPage(driver())
                .login(ConfigReader.userName(), ConfigReader.userPassword());

        Assert.assertEquals(inventoryPage.getPageTitle(), "Products", "Products page was not displayed after login");
    }

    @Test(description = "Wrong credentials show an error and keep the user on the login page")
    public void invalidPasswordShowsError() {
        LoginPage loginPage = new LoginPage(driver())
                .attemptLogin(ConfigReader.userName(), "wrong_password");

        Assert.assertTrue(loginPage.getErrorMessage().contains("Username and password do not match"),
                "Unexpected login error message: " + loginPage.getErrorMessage());
    }
}
