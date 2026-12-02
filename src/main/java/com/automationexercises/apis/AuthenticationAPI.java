package com.automationexercises.apis;

import com.automationexercises.utils.logs.LogsManager;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;

import java.util.Map;

public class AuthenticationAPI {
    private static final String VERIFY_LOGIN_ENDPOINT = "/verifyLogin";
    private Response response;

    @Step("Verify login with email and password")
    public AuthenticationAPI verifyLogin(String email, String password) {
        response = RestAssured.given()
                .spec(Builder.getUserManagementRequestSpecification(Map.of("email", email, "password", password)))
                .post(VERIFY_LOGIN_ENDPOINT);
        LogsManager.info(response.asPrettyString());
        return this;
    }

    @Step("Verify login when the email parameter is missing")
    public AuthenticationAPI verifyLoginWithoutEmail(String password) {
        response = RestAssured.given()
                .spec(Builder.getUserManagementRequestSpecification(Map.of("password", password)))
                .post(VERIFY_LOGIN_ENDPOINT);
        LogsManager.info(response.asPrettyString());
        return this;
    }

    @Step("Verify API status {expectedStatus} and message {expectedMessage}")
    public AuthenticationAPI verifyResponse(int expectedStatus, String expectedMessage) {
        Assert.assertEquals(response.statusCode(), 200, "Unexpected HTTP transport status");
        Assert.assertEquals(ApiResponseUtils.getResponseCode(response), expectedStatus,
                "Unexpected API responseCode");
        Assert.assertEquals(ApiResponseUtils.getMessage(response), expectedMessage,
                "Unexpected API response message");
        return this;
    }
}
