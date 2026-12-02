package com.automationexercises.pages;

import com.automationexercises.drivers.GUIDriver;
import com.automationexercises.utils.dataReader.PropertyReader;
import com.automationexercises.utils.logs.LogsManager;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.io.File;

public class ProductDetailsPage {
    private final GUIDriver driver;
    public ProductDetailsPage(GUIDriver driver) {
        this.driver = driver;
    }

    //variables
    private String productDetailsEndpoint = "/product_details/35";
    //locators
    private final By productName = By.cssSelector(".product-information > h2");
    private final By productPrice = By.cssSelector(".product-information > span > span");
    private final By name = By.id("name");
    private final By email = By.id("email");
    private final By reviewTextArea = By.id("review");
    private final By reviewSubmitButton = By.id("button-review");
    private final By reviewMessage = By.cssSelector("#review-section span");
    private final By quantity = By.id("quantity");
    private final By addToCartButton = By.cssSelector("button.cart");
    private final By viewCartButton = By.cssSelector("#cartModal a[href='/view_cart']");
    private final By cartModal = By.id("cartModal");

    //actions
    public ProductDetailsPage navigate(){
        driver.browser().navigateTo(PropertyReader.getProperty("baseUrlWeb") + productDetailsEndpoint);
        return this;
    }

    @Step("Write a review for the product with name: {name}, email: {email} and review text: {reviewText}")
    public ProductDetailsPage addReview(String name, String email, String reviewText) {
        driver.element().type(this.name, name);
        driver.element().type(this.email, email);
        driver.element().type(this.reviewTextArea, reviewText);
        driver.element().click(this.reviewSubmitButton);
        return this;
    }

    @Step("Add product to cart with quantity {quantity}")
    public ProductDetailsPage addToCartWithQuantity(String quantity) {
        driver.browser().dismissAdOverlayIfPresent();
        driver.element().type(this.quantity, quantity).click(addToCartButton);
        new com.automationexercises.utils.WaitManager(driver.get())
                .fluentWait().until(ExpectedConditions.visibilityOfElementLocated(cartModal));
        return this;
    }

    @Step("Open cart from the add-to-cart confirmation")
    public CartPage clickViewCart() {
        driver.browser().dismissAdOverlayIfPresent();
        new com.automationexercises.utils.WaitManager(driver.get())
                .fluentWait().until(ExpectedConditions.elementToBeClickable(viewCartButton));
        driver.element().click(viewCartButton);
        return new CartPage(driver);
    }

    //validations

    @Step("Verify Product Details")
    public ProductDetailsPage verifyProductDetails(String expectedProductName, String expectedProductPrice) {
        String actualProductName = driver.element().getText(productName)
                .replaceAll("\\s+", " ")
                .trim();
        String actualProductPrice = driver.element().getText(productPrice);
        LogsManager.info("Verifying product details: Name - " + actualProductName + ", Price - " + actualProductPrice);
        driver.validation().Equals(actualProductName, expectedProductName, "Product name does not match expected value");
        driver.validation().Equals(actualProductPrice, expectedProductPrice, "Product price does not match expected value");
        return this;
    }

    @Step("Verify Review Message")
    public ProductDetailsPage verifyReviewMessage(String expectedReviewMessage) {
        String actualReviewMessage = driver.element().getText(reviewMessage);
        LogsManager.info("Verifying review message: " + actualReviewMessage);
        driver.verification().Equals(actualReviewMessage, expectedReviewMessage, "Review message does not match expected value");
        return this;
    }
    }



