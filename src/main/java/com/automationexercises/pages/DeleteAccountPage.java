package com.automationexercises.pages;

import com.automationexercises.drivers.GUIDriver;
import com.automationexercises.pages.components.NavigationBarComponent;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class DeleteAccountPage {
    private final GUIDriver driver;
    private final By accountDeletedLabel = By.xpath("//h2/b[normalize-space()='Account Deleted!']");
    private final By continueButton = By.cssSelector("[data-qa='continue-button']");

    public DeleteAccountPage(GUIDriver driver) {
        this.driver = driver;
    }

    @Step("Verify that the account was deleted")
    public DeleteAccountPage verifyAccountDeleted() {
        driver.verification().isElementVisible(accountDeletedLabel);
        return this;
    }

    @Step("Continue after account deletion")
    public NavigationBarComponent clickContinue() {
        driver.element().click(continueButton);
        return new NavigationBarComponent(driver);
    }
}
