package com.aurgho.framework.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

/**
 * One ExtentReports instance for the whole run, plus one ExtentTest per thread
 * (ThreadLocal, same idea as DriverFactory) so parallel tests log to the right entry.
 */
public final class ExtentManager {

    public static final String REPORT_PATH = "reports/ExtentReport.html";

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);
            spark.config().setDocumentTitle("Automation Test Report");
            spark.config().setReportName("Insurance & Risk Test Automation Framework");
            spark.config().setTheme(Theme.STANDARD);

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Vehicle Insurance app", ConfigReader.get("vehicleAppUrl"));
            extent.setSystemInfo("Insurance Broker app", ConfigReader.get("brokerAppUrl"));
            extent.setSystemInfo("Browser", System.getProperty("browser", ConfigReader.get("browser")));
            extent.setSystemInfo("Headless", ConfigReader.get("headless"));
            extent.setSystemInfo("Java", System.getProperty("java.version"));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Tester", "Aurgho Chakraborty");
        }
        return extent;
    }

    public static void setTest(ExtentTest test) {
        CURRENT_TEST.set(test);
    }

    public static ExtentTest getTest() {
        return CURRENT_TEST.get();
    }

    public static void removeTest() {
        CURRENT_TEST.remove();
    }
}
