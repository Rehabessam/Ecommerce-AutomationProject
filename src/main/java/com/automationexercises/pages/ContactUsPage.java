package com.automationexercises.pages;

import com.automationexercises.drivers.GUIDriver;
import com.automationexercises.pages.components.NavigationBarComponent;
import com.automationexercises.utils.dataReader.PropertyReader;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.NoAlertPresentException;

public class ContactUsPage {
    private final GUIDriver driver;
    private final By getInTouchHeading = By.xpath("//div[@class='contact-form']//h2[normalize-space()='Get In Touch']");
    private final By name = By.name("name");
    private final By email = By.name("email");
    private final By subject = By.name("subject");
    private final By message = By.id("message");
    private final By fileUpload = By.name("upload_file");
    private final By submitButton = By.name("submit");
    private final By successMessage = By.cssSelector(".status.alert-success");

    public ContactUsPage(GUIDriver driver) {
        this.driver = driver;
    }

    @Step("Verify the contact form is displayed")
    public ContactUsPage verifyFormVisible() {
        driver.verification().isElementVisible(getInTouchHeading);
        return this;
    }

    @Step("Fill the contact form")
    public ContactUsPage fillForm(String nameText, String emailText, String subjectText, String messageText) {
        driver.element().type(name, nameText)
                .type(email, emailText)
                .type(subject, subjectText)
                .type(message, messageText);
        return this;
    }

    @Step("Upload a file to the contact form")
    public ContactUsPage uploadFile(String filePath) {
        driver.element().uploadFile(fileUpload, filePath);
        return this;
    }

    @Step("Submit the contact form")
    public ContactUsPage submit() {
        driver.element().click(submitButton);
        try {
            driver.get().switchTo().alert().accept();
        } catch (NoAlertPresentException ignored) {
            // The current site may submit inline without showing a confirmation dialog.
        }
        return this;
    }

    @Step("Verify contact form submission message")
    public ContactUsPage verifySubmitted(String expectedMessage) {
        driver.verification().Equals(driver.element().getText(successMessage), expectedMessage,
                "Contact form success message did not match");
        return this;
    }

    @Step("Return to the home page")
    public NavigationBarComponent clickHome() {
        driver.browser().navigateTo(PropertyReader.getProperty("baseUrlWeb"));
        return new NavigationBarComponent(driver);
    }
}
