package com.testmu.listeners;

import com.testmu.utils.DriverManager;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;

/**
 * AllureTestListener: attaches screenshots and logs to Allure on test events.
 */
public class AllureTestListener implements ITestListener {

    private static final Logger logger = LogManager.getLogger(AllureTestListener.class);

    @Override
    public void onTestFailure(ITestResult result) {
        logger.error("FAILED: {}", result.getName());
        attachScreenshot("Failure - " + result.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        logger.info("STARTED: {}.{}", result.getTestClass().getName(), result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        logger.info("PASSED: {}", result.getName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        logger.warn("SKIPPED: {} — Reason: {}", result.getName(), result.getThrowable());
    }

    private void attachScreenshot(String name) {
        try {
            WebDriver driver = DriverManager.getDriver();
            if (driver instanceof TakesScreenshot) {
                byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                Allure.addAttachment(name, new ByteArrayInputStream(screenshot));
            }
        } catch (Exception e) {
            logger.warn("Could not capture screenshot in listener: {}", e.getMessage());
        }
    }
}
