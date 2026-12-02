package com.automationexercises.pages;

import com.automationexercises.drivers.GUIDriver;
import com.automationexercises.pages.components.NavigationBarComponent;
import com.automationexercises.utils.dataReader.PropertyReader;
import com.automationexercises.utils.logs.LogsManager;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ProductsPage {
    private final GUIDriver driver;
    public NavigationBarComponent navigationBar;

    public ProductsPage(GUIDriver driver) {
        this.driver = driver;
        this.navigationBar = new NavigationBarComponent(driver);
    }

    //variables
    private String productPage = "/products";
    //locators
    private final By searchField = By.id("search_product");
    private final By searchButton = By.id("submit_search");
    private final By itemAddedLabel = By.cssSelector(".modal-body > p");
    private final By viewCartButton = By.cssSelector("#cartModal > div > div > div.modal-body > p:nth-child(2) > a > u");
    private final By continueShoppingButton = By.cssSelector(".modal-footer >button");
    private final By cartModal = By.id("cartModal");

    //dynamic locators
    private By productName(String productName) {
        return By.xpath("//div[contains(@class,'product-image-wrapper')][.//div[@class='productinfo text-center']/p[normalize-space()='"
                + productName + "']]//div[@class='productinfo text-center']/p");
    }

    private By productPrice(String productName){
        return By.xpath("//div[contains(@class,'product-image-wrapper')][.//div[@class='productinfo text-center']/p[normalize-space()='"
                + productName + "']]//div[@class='productinfo text-center']/h2");
    }

    private By addToCartButton(String productName) {
        return By.xpath("//div[contains(@class,'product-image-wrapper')][.//div[contains(@class,'overlay-content')]/p[normalize-space()='"
                + productName + "']]//div[contains(@class,'overlay-content')]//a[contains(@class,'add-to-cart')]");
    }

    private By hoverOnProduct(String productName) {
        return By.xpath("//div[contains(@class,'product-image-wrapper')][.//div[@class='productinfo text-center']/p[normalize-space()='"
                + productName + "']]");
    }

    private By viewProduct(String productName) {
        return By.xpath("//div[contains(@class,'product-image-wrapper')][.//div[@class='productinfo text-center']/p[normalize-space()='"
                + productName + "']]//div[contains(@class,'choose')]//a[contains(@href,'/product_details/')]");
    }

    //actions
    @Step("Navigate to Products Page")
    public ProductsPage navigate()
    {
        driver.browser().navigateTo(PropertyReader.getProperty("baseUrlWeb") + productPage);
        new com.automationexercises.utils.WaitManager(driver.get())
                .fluentWait().until(ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector(".product-image-wrapper")));
        return this;
    }

    @Step("Search for product: {productName}")
    public ProductsPage searchProduct(String productName) {
        driver.element().type(searchField,productName).click(searchButton);
        return this;
    }

    @Step("Click on Add to Cart button for product: {productName}")
    public ProductsPage clickOnAddToCart(String productName) {
        By productCard = hoverOnProduct(productName);
        By addButton = addToCartButton(productName);
        new com.automationexercises.utils.WaitManager(driver.get())
                .fluentWait().until(ExpectedConditions.presenceOfElementLocated(productCard));
        new com.automationexercises.utils.WaitManager(driver.get())
                .fluentWait().until(d -> {
                    driver.browser().dismissAdOverlayIfPresent();
                    WebElement card = d.findElement(productCard);
                    ((JavascriptExecutor) d).executeScript(
                            "arguments[0].scrollIntoView({block:'center', inline:'center'});", card);
                    new Actions(d).moveToElement(card).perform();

                    // Ads can appear after the initial page check and cover the product controls.
                    if (driver.browser().dismissAdOverlayIfPresent()) {
                        card = d.findElement(productCard);
                        new Actions(d).moveToElement(card).perform();
                    }

                    WebElement button = d.findElements(addButton).stream()
                            .filter(WebElement::isDisplayed)
                            .filter(WebElement::isEnabled)
                            .findFirst()
                            .orElse(null);
                    if (button == null) {
                        return false;
                    }

                    try {
                        button.click();
                        return true;
                    } catch (ElementClickInterceptedException blockedByOverlay) {
                        boolean adDismissed = driver.browser().dismissAdOverlayIfPresent();
                        LogsManager.debug("Add to Cart is covered for " + productName
                                + "; ad dismissed=" + adDismissed + ", retrying hover and click");
                        return false;
                    }
                });
        LogsManager.info("Clicked Add to Cart button in the hovered product card: " + productName);
        new com.automationexercises.utils.WaitManager(driver.get())
                .fluentWait().until(ExpectedConditions.visibilityOfElementLocated(cartModal));
        return this;
    }

    @Step("Click on View Product button for product: {productName}")
    public ProductDetailsPage clickOnViewProduct(String productName) {
        By productLink = viewProduct(productName);
        By detailsHeading = By.cssSelector(".product-information > h2");
        for (int attempt = 0; attempt < 2; attempt++) {
            driver.browser().dismissAdOverlayIfPresent();
            driver.element().click(productLink);
            driver.browser().dismissAdOverlayIfPresent();
            try {
                new com.automationexercises.utils.WaitManager(driver.get())
                        .fluentWait().until(ExpectedConditions.visibilityOfElementLocated(detailsHeading));
                break;
            } catch (TimeoutException timeout) {
                if (attempt == 1) throw timeout;
                LogsManager.warn("Product details did not open after closing an ad; retrying for: " + productName);
            }
        }
        return new ProductDetailsPage(driver);
    }

    @Step("Click on View Cart")
    public CartPage clickOnViewCart() {
        new com.automationexercises.utils.WaitManager(driver.get())
                .fluentWait().until(ExpectedConditions.elementToBeClickable(viewCartButton));
        driver.element().click(viewCartButton);
        return new CartPage(driver);
    }

    @Step("Click on Continue Shopping")
    public ProductsPage clickOnContinueShopping() {
        driver.element().click(continueShoppingButton);
        return this;
    }

    //validations
    @Step("Validate product details for product: {productName} with price: {productPrice}")
    public ProductsPage validateProductDetails(String productName, String productPrice){
        String actualProductName = driver.element().getText(productName(productName));
        String actualProductPrice = driver.element().getText(productPrice(productName));
        LogsManager.info("Validating product details for product: " + actualProductName + " with price: " + actualProductPrice);
        driver.validation().Equals(actualProductName,productName,"Product name does not match");
        driver.validation().Equals(actualProductPrice,productPrice,"Product price does not match");
        return this;
    }

    @Step("Validate item added label contains text: {expectedText}")
    public ProductsPage validateItemAddedLabel(String expectedText) {
        String actualText = driver.element().getText(itemAddedLabel);
        LogsManager.info("Validating item added label contains text: " + actualText);
        driver.verification().Equals(actualText, expectedText, "Item added label does not match expected text");
        return this;
    }

}
