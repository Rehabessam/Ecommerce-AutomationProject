package com.automationexercises.pages;

import com.automationexercises.drivers.GUIDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class PaymentPage {
    private final GUIDriver driver;
    public PaymentPage(GUIDriver driver)
    {
        this.driver = driver;
    }

    //variables
    private String paymentEndpoint = "/payment";

    //locators
    private final By nameOnCard = By.name("name_on_card");
    private final By cardNumber = By.name("card_number");
    private final By cardCvc = By.cssSelector("[name='cvc']");
    private final By cardMonthExpiration = By.name("expiry_month");
    private final By cardYearExpiration = By.name("expiry_year");
    private final By payButton = By.id("submit");
    private final By paymentSuccessMessage = By.cssSelector("h2 > b");
    private final By downloadInvoiceButton = By.xpath("//a[.='Download Invoice']");

    //actions
    @Step("Fill card info")
    public PaymentPage fillCardInfo(String nameOnCard, String cardNumber, String cardCvc, String cardMonthExpiration, String cardYearExpiration)
    {
        driver.browser().dismissAdOverlayIfPresent();
        driver.element().type(this.nameOnCard, nameOnCard)
                .type(this.cardNumber, cardNumber)
                .type(this.cardCvc, cardCvc)
                .type(this.cardMonthExpiration, cardMonthExpiration)
                .type(this.cardYearExpiration, cardYearExpiration)
                .click(payButton);
        return this;
    }

    @Step("Click on download invoice button")
    public PaymentPage clickOnDownloadInvoiceButton()
    {
        driver.element().click(downloadInvoiceButton);
        return this;
    }
    //validations
    @Step("Verify payment success message")
    public PaymentPage verifyPaymentSuccessMessage(String expectedMessage)
    {
        String actualSuccessMessage = driver.element().getText(paymentSuccessMessage);
        driver.verification().Equals(actualSuccessMessage, expectedMessage,"Payment Success Message does not matched");
        return this;
    }

    public PaymentPage verifyDownloadedFile(String invoiceName)
    {
        driver.verification().assertFileExists(invoiceName, "File is not Existed");
        return this;
    }

    @Step("Submit payment without card details")
    public PaymentPage submitWithoutCardDetails() {
        driver.browser().dismissAdOverlayIfPresent();
        new com.automationexercises.utils.WaitManager(driver.get()).fluentWait()
                .until(ExpectedConditions.visibilityOfElementLocated(nameOnCard));
        driver.element().click(payButton);
        return this;
    }

    @Step("Verify blank payment submission remains on the payment form")
    public PaymentPage verifyPaymentFormRemainsOpen() {
        driver.verification().Equals(
                String.valueOf(driver.browser().getCurrentUrl().endsWith(paymentEndpoint)),
                "true",
                "Blank payment submission left the payment page");
        driver.verification().isElementVisible(cardNumber);
        return this;
    }
}
