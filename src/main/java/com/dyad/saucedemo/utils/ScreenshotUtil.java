package com.dyad.saucedemo.utils;

import com.dyad.saucedemo.driver.DriverFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public final class ScreenshotUtil {

    private static final Logger LOG = LogManager.getLogger(ScreenshotUtil.class);

    private ScreenshotUtil() {
    }

    /** Returns the current browser view as Base64 PNG, or null when no browser is available. */
    public static String captureBase64() {
        try {
            return ((TakesScreenshot) DriverFactory.getDriver()).getScreenshotAs(OutputType.BASE64);
        } catch (RuntimeException e) {
            LOG.warn("Screenshot could not be captured: {}", e.getMessage());
            return null;
        }
    }
}
