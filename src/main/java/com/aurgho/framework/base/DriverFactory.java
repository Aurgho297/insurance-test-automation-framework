package com.aurgho.framework.base;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import com.aurgho.framework.utils.ConfigReader;

/**
 * Creates and hands out WebDriver instances.
 *
 * Uses ThreadLocal so that every test thread gets its own browser.
 * This is what makes parallel execution safe later on.
 *
 * No driver .exe downloads are needed: Selenium Manager (built into Selenium 4.6+)
 * finds or downloads the matching driver automatically.
 */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    /**
     * Public demo sites show Google pop-up ads that can cover buttons and make tests flaky.
     * Mapping these ad hosts to "not found" stops them from loading at all.
     */
    private static final String AD_BLOCK_RULES = "MAP googleads.g.doubleclick.net ~NOTFOUND,"
            + " MAP pagead2.googlesyndication.com ~NOTFOUND,"
            + " MAP tpc.googlesyndication.com ~NOTFOUND,"
            + " MAP ep1.adtrafficquality.google ~NOTFOUND,"
            + " MAP ep2.adtrafficquality.google ~NOTFOUND,"
            + " MAP www.googletagservices.com ~NOTFOUND,"
            + " MAP fundingchoicesmessages.google.com ~NOTFOUND,"
            + " MAP cdn.convertbox.com ~NOTFOUND"; // pop-up sign-up boxes on the Guru99 demo site

    private DriverFactory() {
    }

    public static void initDriver(String browser) {
        boolean headless = ConfigReader.getBoolean("headless");
        boolean blockAds = ConfigReader.getBoolean("blockAds");
        WebDriver driver;

        switch (browser.toLowerCase()) {
            case "firefox": {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                driver = new FirefoxDriver(options);
                break;
            }
            case "edge": {
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                if (blockAds) {
                    options.addArguments("--host-resolver-rules=" + AD_BLOCK_RULES);
                }
                driver = new EdgeDriver(options);
                break;
            }
            case "chrome":
            default: {
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                    // Recommended for Linux CI machines (GitHub Actions): avoids crashes from a small /dev/shm
                    options.addArguments("--disable-dev-shm-usage");
                }
                if (blockAds) {
                    options.addArguments("--host-resolver-rules=" + AD_BLOCK_RULES);
                }
                options.addArguments("--window-size=1920,1080");
                options.addArguments("--disable-notifications");
                driver = new ChromeDriver(options);
                break;
            }
        }

        if (!headless) {
            driver.manage().window().maximize();
        }
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getInt("pageLoadTimeout")));
        DRIVER.set(driver);
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("Driver not started. Call DriverFactory.initDriver() first.");
        }
        return driver;
    }

    /** For listeners: returns the driver if this thread has one, otherwise null (never throws). */
    public static WebDriver getDriverOrNull() {
        return DRIVER.get();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove(); // prevents memory leaks between tests
        }
    }
}
