package com.testmu.listeners;

import com.testmu.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * RetryAnalyzer: automatically retries failed tests up to configured count.
 * Attach via @Test(retryAnalyzer = RetryAnalyzer.class) or globally via listener.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger logger = LogManager.getLogger(RetryAnalyzer.class);
    private int retryCount = 0;
    private static final int MAX_RETRY = ConfigManager.getConfig().retryCount();

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY) {
            retryCount++;
            logger.warn("Retrying test '{}' — attempt {}/{}", result.getName(), retryCount, MAX_RETRY);
            return true;
        }
        logger.error("Test '{}' failed after {} retries.", result.getName(), MAX_RETRY);
        return false;
    }
}
