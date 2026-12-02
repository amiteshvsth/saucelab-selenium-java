package com.dyad.saucedemo.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.dyad.saucedemo.config.ConfigReader;

/**
 * Owns the single Extent report for the whole run. The HTML file is self-contained,
 * with failure screenshots embedded, so it can be shared as one file.
 */
public final class ExtentManager {

    public static final String REPORT_PATH = "reports/ExtentReport.html";

    private static ExtentReports extentReports;

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extentReports == null) {
            ExtentSparkReporter reporter = new ExtentSparkReporter(REPORT_PATH);
            reporter.config().setReportName("SauceDemo Order Validation");
            reporter.config().setDocumentTitle("SauceDemo Test Execution Report");

            extentReports = new ExtentReports();
            extentReports.attachReporter(reporter);
            extentReports.setSystemInfo("Application", ConfigReader.baseUrl());
            extentReports.setSystemInfo("Browser", ConfigReader.browser());
            extentReports.setSystemInfo("Headless", String.valueOf(ConfigReader.headless()));
            extentReports.setSystemInfo("Operating system", System.getProperty("os.name"));
            extentReports.setSystemInfo("Java version", System.getProperty("java.version"));
        }
        return extentReports;
    }
}
