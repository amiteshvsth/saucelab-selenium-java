package com.dyad.saucedemo.reporting;

import com.aventstack.extentreports.ExtentTest;

/**
 * Holds the report entry of the test running on the current thread so that test
 * code can add readable steps to it.
 */
public final class ExtentTestManager {

    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private ExtentTestManager() {
    }

    public static ExtentTest start(String name, String description) {
        ExtentTest test = ExtentManager.getInstance().createTest(name, description);
        CURRENT_TEST.set(test);
        return test;
    }

    public static ExtentTest current() {
        return CURRENT_TEST.get();
    }

    public static void step(String message) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.info(message);
        }
    }

    public static void end() {
        CURRENT_TEST.remove();
    }
}
