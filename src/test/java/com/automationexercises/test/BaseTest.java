package com.automationexercises.test;

import com.automationexercises.drivers.GUIDriver;
import com.automationexercises.drivers.WebDriverProvider;
import com.automationexercises.utils.dataReader.JsonReader;
import org.openqa.selenium.WebDriver;

public class BaseTest implements WebDriverProvider {
    protected GUIDriver driver;
    protected JsonReader testData;

    public void beforeClass()
    {
        testData = new JsonReader("register-data");
    }

    @Override
    public WebDriver getWebDriver() {
        return driver.get();
    }
}