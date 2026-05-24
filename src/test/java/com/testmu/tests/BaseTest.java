package com.testmu.tests;

import com.testmu.config.ConfigManager;
import com.testmu.config.FrameworkConfig;
import com.testmu.utils.DriverManager;
import com.testmu.utils.ScreenshotUtils;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.io.ByteArrayInputStream;

/**
 * BaseTest: lifecycle management for all UI tests.
 * Handles driver init/quit, screenshot on failure, and Allure integration.
 */
public class BaseTest {

    protected final Logger logger = LogManager.getLogger(this.getClass());
    protected final FrameworkConfig config = ConfigManager.getConfig();

    @Parameters({"browser"})
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional String browser) {
        String resolvedBrowser = browser != null ? browser : config.browser();
        logger.info("=== Test Setup: browser={} ===", resolvedBrowser);
        DriverManager.initDriver(resolvedBrowser);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            logger.error("Test FAILED: {}", result.getName());
            if (config.screenshotOnFailure()) {
                try {
                    WebDriver driver = DriverManager.getDriver();
                    byte[] screenshot = ((TakesScreenshot) driver)
                            .getScreenshotAs(OutputType.BYTES);
                    Allure.addAttachment(
                            "Failure Screenshot - " + result.getName(),
                            new ByteArrayInputStream(screenshot));
                    ScreenshotUtils.saveToFile(screenshot, result.getName());
                } catch (Exception e) {
                    logger.warn("Could not capture screenshot: {}", e.getMessage());
                }
            }
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            logger.info("Test PASSED: {}", result.getName());
        } else {
            logger.warn("Test SKIPPED: {}", result.getName());
        }
        DriverManager.quitDriver();
    }
}
