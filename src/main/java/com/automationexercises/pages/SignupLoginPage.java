package com.automationexercises.pages;

import com.automationexercises.drivers.GUIDriver;
import com.automationexercises.pages.components.NavigationBarComponent;
import com.automationexercises.utils.dataReader.PropertyReader;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class SignupLoginPage {
    private GUIDriver driver;
    private final String signupLoginEndpoint = "/login";
    public NavigationBarComponent navigationBar;

    public SignupLoginPage(GUIDriver driver) {
        this.driver = driver;
        navigationBar = new NavigationBarComponent(driver);
    }

    //locators
    private final By loginEmail = By.cssSelector("input[data-qa='login-email']");
    private final By loginPassword = By.cssSelector("input[data-qa='login-password']");
    private final By loginButton = By.cssSelector("button[data-qa='login-button']");
    private final By signupName = By.cssSelector("input[data-qa='signup-name']");
    private final By signupEmail = By.cssSelector("input[data-qa='signup-email']");
    private final By signupButton = By.cssSelector("button[data-qa='signup-button']");
    private final By signupLabel = By.cssSelector(".signup-form > h2");
    private final By loginLabel = By.cssSelector(".login-form > h2");
    private final By loginError = By.cssSelector(".login-form  p");
    private final By registerError = By.cssSelector(".signup-form p");


    //actions
    @Step("Navigate to Register/Login page")
    public SignupLoginPage navigate() {
        driver.browser().navigateTo(PropertyReader.getProperty("baseUrlWeb") + signupLoginEndpoint);
        return this;
    }

    @Step("Enter name {email} in login field")
    public SignupLoginPage enterLoginEmail(String email) {
        driver.element().type(loginEmail, email);
        return this;
    }

    @Step("Enter password {password} in login field")
    public SignupLoginPage enterLoginPassword(String password) {
        driver.element().type(loginPassword, password);
        return this;
    }

    @Step("Click on login button")
    public SignupLoginPage clickLoginButton() {
        driver.element().click(loginButton);
        return this;
    }

    @Step("Enter name {name} in signup field")
    public SignupLoginPage enterSignupName(String name) {
        driver.element().type(signupName, name);
        return this;
    }

    @Step("Enter email {email} in signup field")
    public SignupLoginPage enterSignupEmail(String email) {
        driver.element().type(signupEmail, email);
        return this;
    }

    @Step("Click on signup button")
    public SignupLoginPage clickSignupButton() {
        driver.element().click(signupButton);
        return new SignupLoginPage(driver);
    }

    //validations
    @Step("Verify new user signup is visible")
    public SignupLoginPage verifyNewUserSignupVisible() {
        driver.verification().isElementVisible(signupLabel);
        return this;
    }

    @Step("Verify login form is visible")
    public SignupLoginPage verifyLoginFormVisible() {
        driver.verification().isElementVisible(loginLabel);
        return this;
    }

    @Step("Verify login error message {errorExpected}")
    public SignupLoginPage verifyLoginErrorMessage(String errorExpected) {
        String errorActual = driver.element().getText(loginError);
        driver.verification().Equals(errorActual, errorExpected, "Login error message is not as expected");
        return this;
    }

    @Step("Verify register error message {errorExpected}")
    public SignupLoginPage verifyRegisterErrorMessage(String errorExpected) {
        String errorActual = driver.element().getText(registerError);
        driver.verification().Equals(errorActual, errorExpected, "Register error message is not as expected");
        return this;
    }
}

