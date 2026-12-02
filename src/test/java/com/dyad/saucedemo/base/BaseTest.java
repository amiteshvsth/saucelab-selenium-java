package com.dyad.saucedemo.base;

import com.dyad.saucedemo.config.ConfigReader;
import com.dyad.saucedemo.driver.DriverFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Starts a fresh browser on the application home page before every test
 * and always closes it afterwards, even when the test fails.
 */
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.initDriver();
        log.info("Opening {} in {} (headless={})",
                ConfigReader.baseUrl(), ConfigReader.browser(), ConfigReader.headless());
        driver().get(ConfigReader.baseUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    protected WebDriver driver() {
        return DriverFactory.getDriver();
    }
}
