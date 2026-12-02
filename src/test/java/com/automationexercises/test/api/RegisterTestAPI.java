package com.automationexercises.test.api;

import com.automationexercises.apis.UserManagementAPI;
import com.automationexercises.test.BaseTest;
import com.automationexercises.utils.TimeManager;
import com.automationexercises.utils.dataReader.JsonReader;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class RegisterTestAPI extends BaseTest {
    String timestamp = TimeManager.getSimpleTimestamp();

    @Test
    public void registerTest() {
        String email = testData.getJsonData("email") + timestamp + "@gmail.com";
        new UserManagementAPI().createRegisterUserAccount(
                        testData.getJsonData("name"),
                        email,
                        testData.getJsonData("password"),
                        testData.getJsonData("titleMale"),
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
                .verifyUserCreatedSuccessfully();

        new UserManagementAPI()
                .deleteUserAccount(email, testData.getJsonData("password"))
                .verifyUserDeletedSuccessfully();
    }
    //Configurations
    @BeforeClass
    protected void setUp() {
        testData = new JsonReader("register-data");
    }

}
