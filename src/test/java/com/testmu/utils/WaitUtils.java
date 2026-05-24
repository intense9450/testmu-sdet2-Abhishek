package com.testmu.utils;

import com.testmu.config.ConfigManager;
import com.testmu.config.FrameworkConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * WaitUtils: centralised explicit wait and retry helpers.
 * All waits are config-driven; no hardcoded timeouts in tests.
 */
public class WaitUtils {

    private static final Logger logger = LogManager.getLogger(WaitUtils.class);
    private final WebDriver driver;
    private final FrameworkConfig config = ConfigManager.getConfig();
    private final WebDriverWait wait;

    public WaitUtils(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(config.explicitWait()));
    }

    // ─── Element Waits ──────────────────────────────────────────

    public WebElement waitForVisible(By locator) {
        logger.debug("Waiting for visible: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForVisible(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    public WebElement waitForClickable(By locator) {
        logger.debug("Waiting for clickable: {}", locator);
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement waitForClickable(WebElement element) {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    public boolean waitForInvisible(By locator) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public boolean waitForTextInElement(By locator, String text) {
        return wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    public boolean waitForUrlContains(String fragment) {
        return wait.until(ExpectedConditions.urlContains(fragment));
    }

    public boolean waitForTitleNotBlank() {
        return wait.until(driver -> {
            String title = driver.getTitle();
            return title != null && !title.isBlank();
        });
    }

    // ─── Fluent Wait (for polling) ──────────────────────────────

    public WebElement fluentWait(By locator, int timeoutSec, int pollMs) {
        FluentWait<WebDriver> fluentWait = new FluentWait<>(driver)
            .withTimeout(Duration.ofSeconds(timeoutSec))
            .pollingEvery(Duration.ofMillis(pollMs))
            .ignoring(NoSuchElementException.class)
            .ignoring(StaleElementReferenceException.class);
        return fluentWait.until(d -> d.findElement(locator));
    }

    // ─── Retry Logic ────────────────────────────────────────────

    /**
     * Retries a supplier up to maxAttempts times, waiting delayMs between each.
     * Useful for flaky elements or eventual-consistency scenarios.
     */
    public static <T> T retry(Supplier<T> action, int maxAttempts, long delayMs) {
        int attempt = 0;
        Exception lastException = null;
        while (attempt < maxAttempts) {
            try {
                return action.get();
            } catch (Exception e) {
                lastException = e;
                attempt++;
                logger.warn("Retry attempt {} failed: {}", attempt, e.getMessage());
                if (attempt < maxAttempts) {
                    try { Thread.sleep(delayMs); } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
        throw new RuntimeException("All " + maxAttempts + " retry attempts failed.", lastException);
    }

    /**
     * Retries a runnable action.
     */
    public static void retryVoid(Runnable action, int maxAttempts, long delayMs) {
        retry(() -> { action.run(); return null; }, maxAttempts, delayMs);
    }

    // ─── Hard Wait (use sparingly, only when unavoidable) ───────

    public static void hardWait(long ms) {
        logger.warn("Hard wait called for {}ms — refactor if possible.", ms);
        try { Thread.sleep(ms); } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
