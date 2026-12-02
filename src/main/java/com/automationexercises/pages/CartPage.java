package com.automationexercises.pages;

import com.automationexercises.drivers.GUIDriver;
import com.automationexercises.utils.WaitManager;
import com.automationexercises.utils.dataReader.PropertyReader;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class CartPage {
    private final GUIDriver driver;

    public CartPage(GUIDriver driver) {
        this.driver = driver;
    }

    //variables
    private final String cartEndPoint = "/view_cart";
    //locators
    private final By proceedToCheckoutButton = By.xpath("//a[.='Proceed To Checkout']");
    private final By emptyCartMessage = By.id("empty_cart");

    //dynamic locators
    /*private By productName(String productName)
    {
        return By.xpath("(//h4  /a[.='" + productName + "'])[1]");
    }

    private By productPrice(String productName)
    {
        return By.xpath("(//h4  /a[.='" + productName + "'] //following::td[@class='cart_price'] /p)[1]");
    }

    private By productQuantity(String productName) {
        return By.xpath("(//h4  /a[.='" + productName + "'] //following::td[@class='cart_quantity'] /button)[1]");
    }

    private By productTotal(String productName) {
        return By.xpath("(//h4  /a[.='"+productName+"'] //following::td[@class='cart_total'] /p)[1]");
    }

    private By removeProductDL(String productName) {
        return By.xpath("(//h4  /a[.='"+productName+"'] //following::td[@class='cart_delete'] /a)[1]");
    }*/
    private By productName(String productName) {
        return By.xpath(
                "//tr[.//h4/a[normalize-space()='" + productName.trim() + "']]//h4/a"
        );
    }
    private By productPrice(String productName) {
        return By.xpath(
                "//tr[.//h4/a[normalize-space()='" + productName.trim() + "']]//td[@class='cart_price']/p"
        );
    }

    private By productQuantity(String productName) {
        return By.xpath(
                "//tr[.//h4/a[normalize-space()='" + productName.trim() + "']]//td[@class='cart_quantity']/button"
        );
    }

    private By productTotal(String productName) {
        return By.xpath(
                "//tr[.//h4/a[normalize-space()='" + productName.trim() + "']]//td[@class='cart_total']/p"
        );
    }

    private By removeProductDL(String productName) {
        return By.xpath(
                "//tr[.//h4/a[normalize-space()='" + productName.trim() + "']]//td[@class='cart_delete']/a"
        );
    }

    //actions
    @Step("Navigate To Cart Page")
    public CartPage navigate()
    {
        driver.browser().navigateTo(PropertyReader.getProperty("baseUrlWeb") + cartEndPoint);
        return this;
    }
    @Step("Click On Proceed To Checkout Button")
    public CheckoutPage clickOnProceedToCheckout()
    {
        driver.element().click(proceedToCheckoutButton);
        return new CheckoutPage(driver);
    }

    @Step("Remove Product From Cart")
    public CartPage removeProduct(String pName)
    {
        driver.element().click(removeProductDL(pName));
        return this;
    }

    @Step("Verify product is no longer in the cart")
    public CartPage verifyProductRemoved(String pName) {
        boolean removed = new WaitManager(driver.get()).fluentWait()
                .until(webDriver -> webDriver.findElements(productName(pName)).isEmpty());
        driver.verification().Equals(String.valueOf(removed), "true",
                "Product is still present in the cart: " + pName);
        return this;
    }

    @Step("Verify the cart is empty")
    public CartPage verifyCartEmpty() {
        driver.verification().isElementVisible(emptyCartMessage);
        return this;
    }

    //validations
    /*@Step("Verify Product Details On Cart")
    public CartPage verifyProductDetailsOnCart(String productName, String productPrice, String productQuantity, String productTotal)
    {
        String actualProductName = driver.element().getText(productName(productName));
        String actualProductPrice = driver.element().getText(productPrice(productName));
        String actualProductQuantity = driver.element().getText(productQuantity(productName));
        String actualProductTotal = driver.element().getText(productTotal(productName));
        driver.validation().Equals(actualProductName, productName, "Product Name is not matched");
        driver.validation().Equals(actualProductPrice, productPrice, "Product Price is not matched");
        driver.validation().Equals(actualProductQuantity, productQuantity, "Product Quantity is not matched");
        driver.validation().Equals(actualProductTotal, productTotal, "Product Total is not matched");
        return this;
    }*/

    @Step("Verify Product Details On Cart")
    public CartPage verifyProductDetailsOnCart(
            String expectedProductName,
            String expectedProductPrice,
            String expectedProductQuantity,
            String expectedProductTotal) {

        String actualProductName =
                driver.element().getText(productName(expectedProductName));

        String actualProductPrice =
                driver.element().getText(productPrice(expectedProductName));

        String actualProductQuantity =
                driver.element().getText(productQuantity(expectedProductName));

        String actualProductTotal =
                driver.element().getText(productTotal(expectedProductName));

        driver.validation().Equals(
                actualProductName, expectedProductName,
                "Product Name is not matched");

        driver.validation().Equals(
                actualProductPrice, expectedProductPrice,
                "Product Price is not matched");

        driver.validation().Equals(
                actualProductQuantity, expectedProductQuantity,
                "Product Quantity is not matched");

        driver.validation().Equals(
                actualProductTotal, expectedProductTotal,
                "Product Total is not matched");
        return this;
    }
    }







