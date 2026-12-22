package com.aurgho.tests;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import com.aurgho.framework.base.DriverFactory;
import com.aurgho.framework.utils.ConfigReader;

/**
 * Every UI test class extends this.
 * Opens a fresh browser before each test and closes it after, so tests never depend on each other.
 */
public abstract class BaseTest {

    @Parameters("browser")
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional("") String browser) {
        // Priority: -Dbrowser=... > testng.xml parameter > config.properties
        String chosen = System.getProperty("browser",
                browser.isBlank() ? ConfigReader.get("browser") : browser);
        DriverFactory.initDriver(chosen);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    protected WebDriver driver() {
        return DriverFactory.getDriver();
    }
}
