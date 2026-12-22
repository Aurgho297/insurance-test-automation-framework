package com.aurgho.framework.listeners;

import java.nio.file.Path;
import java.util.Arrays;

import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aurgho.framework.base.DriverFactory;
import com.aurgho.framework.utils.ExtentManager;
import com.aurgho.framework.utils.ScreenshotUtil;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;

/**
 * Hooks into TestNG's test lifecycle (registered in testng.xml):
 * - creates a report entry when each test starts
 * - marks it passed / failed / skipped
 * - on failure, takes a screenshot, saves it to screenshots/ and embeds it in the report
 * - writes the report to disk when the run ends
 */
public class TestListener implements ITestListener {

    @Override
    public void onStart(ITestContext context) {
        ExtentManager.getInstance();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String description = result.getMethod().getDescription();
        String name = result.getMethod().getMethodName();
        ExtentTest test = ExtentManager.getInstance()
                .createTest(description != null ? description : name)
                .assignCategory(result.getMethod().getRealClass().getSimpleName());

        Object[] params = result.getParameters();
        if (params.length > 0) {
            test.info("Test data: " + Arrays.toString(params));
        }
        ExtentManager.setTest(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentManager.getTest().log(Status.PASS, "Passed");
        ExtentManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = ExtentManager.getTest();
        test.log(Status.FAIL, result.getThrowable());

        WebDriver driver = DriverFactory.getDriverOrNull();
        if (driver != null) {
            try {
                Path file = ScreenshotUtil.saveToFile(driver, result.getMethod().getMethodName());
                test.fail("Screenshot at failure (saved to " + file + ")",
                        MediaEntityBuilder.createScreenCaptureFromBase64String(ScreenshotUtil.asBase64(driver)).build());
            } catch (RuntimeException e) {
                test.warning("Could not take screenshot: " + e.getMessage());
            }
        }
        ExtentManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            // A test that RetryAnalyzer re-runs is first reported as "skipped"
            test.log(Status.SKIP, result.getThrowable() != null
                    ? "Skipped / will be retried: " + result.getThrowable().getMessage()
                    : "Skipped");
        }
        ExtentManager.removeTest();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.getInstance().flush();
        System.out.println("Extent report written to " + ExtentManager.REPORT_PATH);
    }
}
