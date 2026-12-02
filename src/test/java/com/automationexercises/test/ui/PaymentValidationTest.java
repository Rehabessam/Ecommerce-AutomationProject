package com.automationexercises.test.ui;

import com.automationexercises.apis.UserManagementAPI;
import com.automationexercises.drivers.GUIDriver;
import com.automationexercises.drivers.UITest;
import com.automationexercises.pages.CartPage;
import com.automationexercises.pages.PaymentPage;
import com.automationexercises.pages.ProductsPage;
import com.automationexercises.pages.SignupLoginPage;
import com.automationexercises.pages.components.NavigationBarComponent;
import com.automationexercises.test.BaseTest;
import com.automationexercises.utils.TimeManager;
import com.automationexercises.utils.dataReader.JsonReader;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@Epic("Automation Exercise")
@Feature("Payment Validation")
@Story("Required payment details")
@Severity(SeverityLevel.CRITICAL)
@Owner("Rehab")
@UITest
public class PaymentValidationTest extends BaseTest {
    private String accountEmail;

    @BeforeClass
    protected void loadTestData() {
        testData = new JsonReader("checkout-data");
    }

    @BeforeMethod
    protected void setUp() {
        accountEmail = null;
        driver = new GUIDriver();
        new NavigationBarComponent(driver).navigate();
        driver.browser().closeExtensionTab();
    }

    @AfterMethod(alwaysRun = true)
    protected void tearDown() {
        try {
            if (accountEmail != null) {
                new UserManagementAPI()
                        .deleteUserAccount(accountEmail, testData.getJsonData("password"))
                        .verifyUserDeletedSuccessfully();
            }
        } finally {
            if (driver != null) driver.quitDriver();
        }
    }

    @Test(description = "Submitting an empty payment form must not place the order")
    public void emptyPaymentDetailsAreRejected() {
        String newEmail = testData.getJsonData("email")
                + TimeManager.getSimpleTimestamp() + "@gmail.com";
        new UserManagementAPI()
                .createRegisterUserAccount(
                        testData.getJsonData("name"), newEmail,
                        testData.getJsonData("password"),
                        testData.getJsonData("titleMale"),
                        testData.getJsonData("day"), testData.getJsonData("month"),
                        testData.getJsonData("year"), testData.getJsonData("firstName"),
                        testData.getJsonData("lastName"), testData.getJsonData("companyName"),
                        testData.getJsonData("address1"), testData.getJsonData("address2"),
                        testData.getJsonData("country"), testData.getJsonData("zipcode"),
                        testData.getJsonData("state"), testData.getJsonData("city"),
                        testData.getJsonData("mobileNumber"))
                .verifyUserCreatedSuccessfully();
        accountEmail = newEmail;

        new SignupLoginPage(driver).navigate()
                .enterLoginEmail(accountEmail)
                .enterLoginPassword(testData.getJsonData("password"))
                .clickLoginButton();

        new ProductsPage(driver).navigate()
                .clickOnAddToCart(testData.getJsonData("product1.name"))
                .clickOnViewCart();
        PaymentPage paymentPage = new CartPage(driver)
                .clickOnProceedToCheckout()
                .clickOnPlaceOrder();

        paymentPage.submitWithoutCardDetails().verifyPaymentFormRemainsOpen();
    }
}
