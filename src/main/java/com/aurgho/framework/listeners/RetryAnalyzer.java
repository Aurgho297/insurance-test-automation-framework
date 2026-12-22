package com.aurgho.framework.listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import com.aurgho.framework.utils.ConfigReader;

/**
 * Re-runs a failed test up to "retryCount" times (config.properties) before reporting it as failed.
 * Useful for UI tests that fail now and then because of network or timing issues on a public site.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private final int maxRetries = ConfigReader.getInt("retryCount");
    private int attempts = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (attempts < maxRetries) {
            attempts++;
            System.out.println("Retrying " + result.getMethod().getMethodName()
                    + " (attempt " + attempts + " of " + maxRetries + ")");
            return true;
        }
        return false;
    }
}
