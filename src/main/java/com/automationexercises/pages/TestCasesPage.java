package com.automationexercises.pages;

import com.automationexercises.drivers.GUIDriver;
import com.automationexercises.utils.dataReader.PropertyReader;
import io.qameta.allure.Step;

public class TestCasesPage {
    private final GUIDriver driver;

    public TestCasesPage(GUIDriver driver) {
        this.driver = driver;
    }

    @Step("Verify the test cases page opened")
    public TestCasesPage verifyPageOpened() {
        String expectedUrl = PropertyReader.getProperty("baseUrlWeb") + "/test_cases";
        driver.verification().assertPageUrl(expectedUrl);
        return this;
    }
}
