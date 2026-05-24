package com.testmu.tests.ui;

import com.testmu.pages.DashboardPage;
import com.testmu.pages.LoginPage;
import com.testmu.tests.BaseTest;
import com.testmu.utils.CustomAssertions;
import io.qameta.allure.*;
import org.testng.annotations.Test;

/**
 * DashboardTest: smoke and regression tests for dashboard.
 * Cross-browser: configured via testng-crossbrowser.xml.
 */
@Epic("Dashboard")
@Feature("Dashboard Interactions")
public class DashboardTest extends BaseTest {

    @Test(description = "Dashboard loads after login",
          groups = {"smoke", "regression"})
    @Severity(SeverityLevel.BLOCKER)
    @Story("Page Load")
    public void testDashboardLoads() {
        LoginPage loginPage = new LoginPage().open();
        String username = config.baseUrl().contains("the-internet") ? "tomsmith" : "eve.holt@reqres.in";
        String password = config.baseUrl().contains("the-internet") ? "SuperSecretPassword!" : "cityslicka";
        DashboardPage dashboard = loginPage.loginAs(username, password);
        CustomAssertions.assertNotBlank(dashboard.getCurrentUrl(), "Dashboard URL");
        logger.info("Dashboard URL after login: {}", dashboard.getCurrentUrl());
    }

    @Test(description = "Dashboard title is non-empty",
          groups = {"smoke"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Page Elements")
    public void testDashboardHasTitle() {
        String username = config.baseUrl().contains("the-internet") ? "tomsmith" : "eve.holt@reqres.in";
        String password = config.baseUrl().contains("the-internet") ? "SuperSecretPassword!" : "cityslicka";
        new LoginPage().open().loginAs(username, password);
        DashboardPage dashboard = new DashboardPage();
        String title = dashboard.getTitle();
        CustomAssertions.assertNotBlank(title, "Dashboard title");
    }

    @Test(description = "Cross-browser: page renders on multiple browsers",
          groups = {"cross-browser", "smoke"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Cross Browser")
    public void testCrossBrowserRender() {
        // This test is run via testng-crossbrowser.xml with browser param
        LoginPage loginPage = new LoginPage().open();
        CustomAssertions.assertNotBlank(loginPage.getTitle(), "Page title on " + config.browser());
        logger.info("Page rendered on browser: {}", config.browser());
    }
}
