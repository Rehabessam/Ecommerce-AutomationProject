package com.automationexercises.test.ui;

import com.automationexercises.apis.UserManagementAPI;
import com.automationexercises.drivers.GUIDriver;
import com.automationexercises.drivers.UITest;
import com.automationexercises.pages.SignupLoginPage;
import com.automationexercises.pages.SignupPage;
import com.automationexercises.pages.components.NavigationBarComponent;
import com.automationexercises.test.BaseTest;
import com.automationexercises.utils.TimeManager;
import com.automationexercises.utils.dataReader.JsonReader;
import io.qameta.allure.*;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@Epic("Automation Exercise - Register Test")
@Feature("UI User Management")
@Story("User Registration")
@Severity(SeverityLevel.CRITICAL)
@Owner("Rehab")
@UITest
public class RegisterTest extends BaseTest {
    String timestamp = TimeManager.getSimpleTimestamp();

    //Tests
    @Description("Verify that user can register successfully with valid credentials")
    @Test
    public void validSignUpTC() {
       new SignupLoginPage(driver).navigate()
               .enterSignupName(testData.getJsonData("name"))
               .enterSignupEmail(testData.getJsonData("email") + timestamp + "@gmail.com")
               .clickSignupButton();

       new SignupPage(driver)
               .fillRegistrationForm(
                       testData.getJsonData("titleFemale"),
                       testData.getJsonData("password"),
                       testData.getJsonData("day"),
                       testData.getJsonData("month"),
                       testData.getJsonData("year"),
                       testData.getJsonData("firstName"),
                       testData.getJsonData("lastName"),
                       testData.getJsonData("companyName"),
                       testData.getJsonData("address1"),
                       testData.getJsonData("address2"),
                       testData.getJsonData("country"),
                       testData.getJsonData("state"),
                       testData.getJsonData("city"),
                       testData.getJsonData("zipcode"),
                       testData.getJsonData("mobileNumber")
               )
               .clickCreateAccountButton()
               .verifyAccountCreated();

       new UserManagementAPI().deleteUserAccount(
               testData.getJsonData("email") + timestamp + "@gmail.com",
               testData.getJsonData("password")
       ).verifyUserDeletedSuccessfully();
    }

    @Description("Verify that user cannot register with invalid credentials")
    @Test
    public void verifyErrorMessageWhenAccountCreatedBeforeTC() {
        //precondition > create a user account
        new UserManagementAPI()
                .createRegisterUserAccount(
                        testData.getJsonData("name"),
                        testData.getJsonData("email") + timestamp + "@gmail.com",
                        testData.getJsonData("password"),
                        testData.getJsonData("titleFemale"),
                        testData.getJsonData("day"),
                        testData.getJsonData("month"),
                        testData.getJsonData("year"),
                        testData.getJsonData("firstName"),
                        testData.getJsonData("lastName"),
                        testData.getJsonData("companyName"),
                        testData.getJsonData("address1"),
                        testData.getJsonData("address2"),
                        testData.getJsonData("country"),
                        testData.getJsonData("zipcode"),
                        testData.getJsonData("state"),
                        testData.getJsonData("city"),
                        testData.getJsonData("mobileNumber")
                )
                .verifyUserCreatedSuccessfully();

        new SignupLoginPage(driver).navigate()
                .enterSignupName(testData.getJsonData("name"))
                .enterSignupEmail(testData.getJsonData("email") + timestamp + "@gmail.com")
                .clickSignupButton()
                .verifyRegisterErrorMessage(testData.getJsonData("messages.error"));

        new UserManagementAPI()
                .deleteUserAccount(
                        testData.getJsonData("email") + timestamp + "@gmail.com",
                        testData.getJsonData("password")
                )
                .verifyUserDeletedSuccessfully();
    }

    //Configurations
    @BeforeClass
    protected void preCondition() {
        testData = new JsonReader("register-data");
    }

    @BeforeMethod
    protected void setUp() {
        driver = new GUIDriver();
        new NavigationBarComponent(driver).navigate();
        driver.browser().closeExtensionTab();
    }

    @AfterMethod
    protected void tearDown() {
        driver.quitDriver();
    }
}
