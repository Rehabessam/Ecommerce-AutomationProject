package com.automationexercises.test.ui;

import com.automationexercises.apis.UserManagementAPI;
import com.automationexercises.drivers.GUIDriver;
import com.automationexercises.drivers.UITest;
import com.automationexercises.pages.DeleteAccountPage;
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
@Feature("Account Session Management")
@Story("Logout and account deletion")
@Severity(SeverityLevel.CRITICAL)
@Owner("Rehab")
@UITest
public class AccountSessionTest extends BaseTest {
    private String accountEmail;

    @BeforeClass
    protected void loadTestData() {
        testData = new JsonReader("login-data");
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

    @Test(description = "Logout returns the user to the login page")
    public void logoutReturnsToLoginPage() {
        createAccountAndLogin();
        new NavigationBarComponent(driver)
                .clickOnLogoutButton()
                .verifyLoginPageVisible();
    }

    @Test(description = "Delete account from the authenticated UI session")
    public void deleteAccountFromUI() {
        createAccountAndLogin();
        DeleteAccountPage deleteAccountPage = new NavigationBarComponent(driver)
                .clickOnDeleteAccountButton();
        deleteAccountPage.verifyAccountDeleted();
        accountEmail = null;
        deleteAccountPage.clickContinue().verifyHomePageLabel();
    }

    private void createAccountAndLogin() {
        String newEmail = testData.getJsonData("email")
                + TimeManager.getSimpleTimestamp() + "@gmail.com";
        new UserManagementAPI()
                .createRegisterUserAccount(
                        testData.getJsonData("name"),
                        newEmail,
                        testData.getJsonData("password"),
                        testData.getJsonData("firstName"),
                        testData.getJsonData("lastName"))
                .verifyUserCreatedSuccessfully();
        accountEmail = newEmail;

        new SignupLoginPage(driver).navigate()
                .enterLoginEmail(accountEmail)
                .enterLoginPassword(testData.getJsonData("password"))
                .clickLoginButton()
                .navigationBar
                .verifyUserLabel(testData.getJsonData("name"));
    }
}
