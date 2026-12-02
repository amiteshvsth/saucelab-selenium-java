package com.dyad.saucedemo.tests;

import com.dyad.saucedemo.base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SmokeTest extends BaseTest {

    @Test(description = "Application home page is reachable and the browser starts correctly")
    public void applicationLoads() {
        Assert.assertEquals(driver().getTitle(), "Swag Labs", "Unexpected home page title");
    }
}
