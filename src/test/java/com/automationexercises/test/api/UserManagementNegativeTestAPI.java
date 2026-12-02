package com.automationexercises.test.api;

import com.automationexercises.apis.UserManagementAPI;
import com.automationexercises.test.BaseTest;
import com.automationexercises.utils.TimeManager;
import com.automationexercises.utils.dataReader.JsonReader;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

@Epic("Automation Exercise API")
@Feature("User Management")
@Story("Invalid account operations")
@Severity(SeverityLevel.CRITICAL)
@Owner("Rehab")
public class UserManagementNegativeTestAPI extends BaseTest {
    @BeforeClass
    protected void loadTestData() {
        testData = new JsonReader("register-data");
    }

    @Test(description = "An email that is already registered cannot create another account")
    public void duplicateEmailIsRejected() {
        String email = uniqueEmail();
        createAccount(email);
        try {
            createAccountRequest(email).verifyUserCreationRejected();
        } finally {
            deleteAccount(email);
        }
    }

    @Test(description = "An incorrect password cannot delete an account")
    public void incorrectPasswordCannotDeleteAccount() {
        String email = uniqueEmail();
        createAccount(email);
        new UserManagementAPI()
                .deleteUserAccount(email, testData.getJsonData("password") + "invalid")
                .verifyUserDeletionRejected();
        deleteAccount(email);
    }

    private String uniqueEmail() {
        return testData.getJsonData("email") + TimeManager.getSimpleTimestamp() + "@gmail.com";
    }

    private void createAccount(String email) {
        createAccountRequest(email).verifyUserCreatedSuccessfully();
    }

    private UserManagementAPI createAccountRequest(String email) {
        return new UserManagementAPI().createRegisterUserAccount(
                testData.getJsonData("name"), email, testData.getJsonData("password"),
                testData.getJsonData("titleFemale"), testData.getJsonData("day"),
                testData.getJsonData("month"), testData.getJsonData("year"),
                testData.getJsonData("firstName"), testData.getJsonData("lastName"),
                testData.getJsonData("companyName"), testData.getJsonData("address1"),
                testData.getJsonData("address2"), testData.getJsonData("country"),
                testData.getJsonData("zipcode"), testData.getJsonData("state"),
                testData.getJsonData("city"), testData.getJsonData("mobileNumber"));
    }

    private void deleteAccount(String email) {
        new UserManagementAPI()
                .deleteUserAccount(email, testData.getJsonData("password"))
                .verifyUserDeletedSuccessfully();
    }
}
