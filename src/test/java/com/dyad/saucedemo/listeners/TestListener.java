package com.dyad.saucedemo.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.dyad.saucedemo.reporting.ExtentManager;
import com.dyad.saucedemo.reporting.ExtentTestManager;
import com.dyad.saucedemo.utils.ScreenshotUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Feeds every test outcome into the Extent report and logs it. A screenshot is taken
 * on failure, which is why this runs before the browser is closed in the teardown.
 */
public class TestListener implements ITestListener, ISuiteListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("TEST STARTED: {}", result.getMethod().getMethodName());
        ExtentTestManager.start(result.getMethod().getMethodName(), result.getMethod().getDescription());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("TEST PASSED: {}", result.getMethod().getMethodName());
        ExtentTestManager.current().pass("Test passed");
        ExtentTestManager.end();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LOG.error("TEST FAILED: {}", result.getMethod().getMethodName(), result.getThrowable());
        ExtentTest test = ExtentTestManager.current();
        String screenshot = ScreenshotUtil.captureBase64();
        if (screenshot == null) {
            test.fail(result.getThrowable());
        } else {
            test.fail(result.getThrowable(),
                    MediaEntityBuilder.createScreenCaptureFromBase64String(screenshot, "Failure screenshot").build());
        }
        ExtentTestManager.end();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("TEST SKIPPED: {}", result.getMethod().getMethodName());
        ExtentTest test = ExtentTestManager.current();
        if (test == null) {
            test = ExtentTestManager.start(result.getMethod().getMethodName(), result.getMethod().getDescription());
        }
        test.skip(result.getThrowable() == null ? "Test skipped" : result.getThrowable().getMessage());
        ExtentTestManager.end();
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentManager.getInstance().flush();
        LOG.info("Extent report written to {}", ExtentManager.REPORT_PATH);
    }
}
