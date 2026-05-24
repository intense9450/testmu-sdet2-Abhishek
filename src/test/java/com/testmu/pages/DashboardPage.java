package com.testmu.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * DashboardPage: main authenticated landing page.
 */
public class DashboardPage extends BasePage {

    @FindBy(css = "[data-testid='dashboard-header'], h1.dashboard-title, .page-header h1")
    private WebElement dashboardHeader;

    @FindBy(css = "[data-testid='user-greeting'], .welcome-message, .user-name")
    private WebElement userGreeting;

    @FindBy(css = "[data-testid='logout-btn'], a[href*='logout'], button.logout")
    private WebElement logoutButton;

    @FindBy(css = "[data-testid='create-btn'], .btn-create, button[id*='create']")
    private WebElement createButton;

    @FindBy(css = "[data-testid='stats-card'], .stats-card, .metric-card")
    private List<WebElement> statsCards;

    @FindBy(css = "[data-testid='nav-menu'] a, nav a, .sidebar a")
    private List<WebElement> navLinks;

    @FindBy(css = "[data-testid='notification-bell'], .notification-icon")
    private WebElement notificationBell;

    // ─── Page Actions ──────────────────────────────────────────

    @Step("Click Create button")
    public DashboardPage clickCreate() {
        click(createButton);
        return this;
    }

    @Step("Log out")
    public LoginPage logout() {
        click(logoutButton);
        return new LoginPage();
    }

    @Step("Click nav link: {linkText}")
    public DashboardPage clickNavLink(String linkText) {
        navLinks.stream()
            .filter(el -> el.getText().trim().equalsIgnoreCase(linkText))
            .findFirst()
            .ifPresent(this::click);
        return this;
    }

    // ─── State / Assertions ────────────────────────────────────

    public boolean isDashboardLoaded() {
        try {
            return isDisplayed(dashboardHeader);
        } catch (Exception e) {
            return false;
        }
    }

    public String getDashboardTitle() {
        return isDisplayed(dashboardHeader) ? getText(dashboardHeader) : driver.getTitle();
    }

    public String getUserGreeting() {
        return isDisplayed(userGreeting) ? getText(userGreeting) : "";
    }

    public int getStatCardCount() {
        return statsCards.size();
    }

    public List<String> getNavLinkTexts() {
        return navLinks.stream().map(WebElement::getText).collect(Collectors.toList());
    }

    public boolean isCreateButtonVisible() {
        return isDisplayed(createButton);
    }

    public boolean isOnDashboard() {
        String url = getCurrentUrl();
        return url.contains("/dashboard") || url.contains("/home") || isDashboardLoaded();
    }
}
