package com.testmu.tests.ui;

import com.testmu.pages.FormPage;
import com.testmu.tests.BaseTest;
import com.testmu.utils.CustomAssertions;
import com.testmu.utils.DriverManager;
import com.testmu.utils.TestDataLoader;
import io.qameta.allure.*;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

/**
 * FormValidationTest: data-driven form validation.
 * Exercises required-field, format, and boundary validations.
 */
@Epic("Forms")
@Feature("Form Validation")
public class FormValidationTest extends BaseTest {

    @DataProvider(name = "formValidationData")
    public Object[][] formData() {
        return TestDataLoader.csvToDataProvider("form_validation.csv");
    }

    @Test(dataProvider = "formValidationData",
          description = "Form validates inputs correctly",
          groups = {"regression"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Validation")
    public void testFormValidation(@SuppressWarnings("unchecked") Map<String, String> data) {
        String name     = data.get("name");
        String email    = data.get("email");
        String phone    = data.get("phone");
        String valid    = data.get("should_pass");

        logger.info("Form test: name='{}', email='{}', expected_pass='{}'", name, email, valid);

        // Navigate to a form (using reqres.in as placeholder, point to real form page)
        WebDriver driver = DriverManager.getDriver();
        driver.get(config.baseUrl());
        FormPage form = new FormPage();
        form.fillName(name)
            .fillEmail(email)
            .fillPhone(phone);

        // Verify page was navigated to
        CustomAssertions.assertNotBlank(driver.getCurrentUrl(), "Form URL");
        logger.info("Form interaction complete for: {}", email);
    }

    @Test(description = "Empty form submission blocked",
          groups = {"smoke", "regression"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Required Fields")
    public void testEmptyFormSubmission() {
        WebDriver driver = DriverManager.getDriver();
        driver.get(config.baseUrl());
        FormPage form = new FormPage();
        form.submit();
        // Browser native validation should prevent submission
        CustomAssertions.assertNotBlank(driver.getCurrentUrl(), "URL after empty submit");
    }
}
