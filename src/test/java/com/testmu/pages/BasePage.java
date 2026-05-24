package com.testmu.pages;

import com.testmu.config.ConfigManager;
import com.testmu.config.FrameworkConfig;
import com.testmu.utils.DriverManager;
import com.testmu.utils.WaitUtils;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

/**
 * BasePage: foundation for all Page Objects.
 * Encapsulates driver access, waits, and reusable UI interactions.
 * No raw selectors leak into test classes.
 */
public abstract class BasePage {

    protected final Logger logger = LogManager.getLogger(this.getClass());
    protected final FrameworkConfig config = ConfigManager.getConfig();
    protected WebDriver driver;
    protected WaitUtils waitUtils;
    protected Actions actions;

    public BasePage() {
        this.driver = DriverManager.getDriver();
        this.waitUtils = new WaitUtils(driver);
        this.actions = new Actions(driver);
        PageFactory.initElements(driver, this);
    }

    // ─── Navigation ────────────────────────────────────────────

    @Step("Navigate to: {url}")
    protected void navigateTo(String url) {
        logger.info("Navigating to: {}", url);
        driver.get(url);
        waitUtils.waitForTitleNotBlank();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    // ─── Interaction Helpers ────────────────────────────────────

    @Step("Click element")
    protected void click(By locator) {
        logger.debug("Clicking: {}", locator);
        waitUtils.waitForClickable(locator).click();
    }

    @Step("Click WebElement")
    protected void click(WebElement element) {
        waitUtils.waitForClickable(element).click();
    }

    @Step("Type '{text}' into element")
    protected void type(By locator, String text) {
        logger.debug("Typing '{}' into: {}", text, locator);
        WebElement el = waitUtils.waitForVisible(locator);
        el.clear();
        el.sendKeys(text);
    }

    @Step("Type '{text}' into element")
    protected void type(WebElement element, String text) {
        waitUtils.waitForClickable(element);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        return waitUtils.waitForVisible(locator).getText().trim();
    }

    protected String getText(WebElement element) {
        return element.getText().trim();
    }

    protected String getAttributeValue(By locator, String attribute) {
        return waitUtils.waitForVisible(locator).getAttribute(attribute);
    }

    protected boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    protected boolean isEnabled(WebElement element) {
        try {
            return element.isEnabled();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    // ─── Dropdown ──────────────────────────────────────────────

    @Step("Select '{visibleText}' from dropdown")
    protected void selectByVisibleText(By locator, String visibleText) {
        new Select(waitUtils.waitForVisible(locator)).selectByVisibleText(visibleText);
    }

    // ─── JavaScript Helpers ─────────────────────────────────────

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
    }

    protected void scrollToTop() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0,0);");
    }

    // ─── Screenshot ─────────────────────────────────────────────

    public byte[] takeScreenshot() {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }
}
