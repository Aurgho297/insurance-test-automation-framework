package com.aurgho.framework.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/** Takes screenshots, both as files (for the screenshots/ folder) and as Base64 (embedded in the report). */
public final class ScreenshotUtil {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtil() {
    }

    /** Saves a PNG to screenshots/<testName>_<timestamp>.png and returns its path. */
    public static Path saveToFile(WebDriver driver, String testName) {
        byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        Path target = Paths.get("screenshots", testName + "_" + LocalDateTime.now().format(STAMP) + ".png");
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, png);
        } catch (IOException e) {
            throw new IllegalStateException("Could not save screenshot to " + target, e);
        }
        return target;
    }

    /** Base64 screenshot, so the report is a single self-contained HTML file. */
    public static String asBase64(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
    }
}
