package com.automationexercises.pages;

import com.automationexercises.drivers.GUIDriver;
import com.automationexercises.pages.components.NavigationBarComponent;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class LogoutPage {
    private final GUIDriver driver;

    public LogoutPage(GUIDriver driver) {
        this.driver = driver;
    }

    @Step("Verify that logout navigates to the login page")
    public LogoutPage verifyLoginPageVisible() {
        driver.verification().isElementVisible(By.cssSelector(".login-form > h2"));
        return this;
    }

    @Step("Navigate to the login page after logout")
    public NavigationBarComponent navigateToHome() {
        return new NavigationBarComponent(driver).navigate();
    }
}
