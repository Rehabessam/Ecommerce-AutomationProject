package com.automationexercises.test.ui;

import com.automationexercises.drivers.GUIDriver;
import com.automationexercises.drivers.UITest;
import com.automationexercises.pages.ProductsPage;
import com.automationexercises.pages.components.NavigationBarComponent;
import com.automationexercises.test.BaseTest;
import com.automationexercises.utils.dataReader.JsonReader;
import io.qameta.allure.*;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@Epic("Automation Exercise - Products Page Tests")
@Feature("UI Products Management")
@Story("Test cases for Products Page functionalities")
@Severity(SeverityLevel.CRITICAL)
@Owner("Rehab")
@UITest
public class ProductsTest extends BaseTest {

    @Test
    @Description("Search for a product and validate its details")
    public void searchForProductWithoutLogin()
    {
        new ProductsPage(driver)
                .navigate()
                .searchProduct(testData.getJsonData("searchedProduct.name"))
                .validateProductDetails(
                        testData.getJsonData("searchedProduct.name"),
                        testData.getJsonData("searchedProduct.price")
                );
    }

    @Test
    @Description("Add a product to the cart and validate the cart details without login")
    public void addProductToCartWithoutLogin()
    {
        new ProductsPage(driver)
                .navigate()
                .clickOnAddToCart(testData.getJsonData("product1.name"))
                .validateItemAddedLabel(testData.getJsonData("messages.cartAdded"));
    }

    //Configurations
    @BeforeClass
    protected void preCondition() {
        testData = new JsonReader("products-data");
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
