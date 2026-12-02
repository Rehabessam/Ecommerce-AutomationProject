package com.automationexercises.test.api;

import com.automationexercises.apis.AuthenticationAPI;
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
@Feature("Authentication")
@Story("Login API validation")
@Severity(SeverityLevel.CRITICAL)
@Owner("Rehab")
public class AuthenticationTestAPI extends BaseTest {
    @BeforeClass
    protected void loadTestData() {
        testData = new JsonReader("login-data");
    }

    @Test(description = "Invalid credentials return a not-found response")
    public void invalidCredentialsAreRejected() {
        new AuthenticationAPI()
                .verifyLogin(
                        testData.getJsonData("email") + TimeManager.getSimpleTimestamp() + "@example.com",
                        testData.getJsonData("password"))
                .verifyResponse(404, "User not found!");
    }

    @Test(description = "Missing email returns a bad-request response")
    public void missingEmailIsRejected() {
        new AuthenticationAPI()
                .verifyLoginWithoutEmail(testData.getJsonData("password"))
                .verifyResponse(400,
                        "Bad request, email or password parameter is missing in POST request.");
    }
}
