package com.automationexercises.test.ui;

import com.automationexercises.drivers.GUIDriver;
import com.automationexercises.drivers.UITest;
import com.automationexercises.pages.CartPage;
import com.automationexercises.pages.ContactUsPage;
import com.automationexercises.pages.ProductsPage;
import com.automationexercises.pages.TestCasesPage;
import com.automationexercises.pages.components.NavigationBarComponent;
import com.automationexercises.test.BaseTest;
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
@Feature("Additional UI Scenarios")
@Story("Contact form, cart quantities, and navigation")
@Severity(SeverityLevel.NORMAL)
@Owner("Rehab")
@UITest
public class AdditionalUITest extends BaseTest {
    private JsonReader contactData;
    private JsonReader cartData;

    @BeforeClass
    protected void loadTestData() {
        contactData = new JsonReader("contact-data");
        cartData = new JsonReader("cart-data");
    }

    @BeforeMethod
    protected void setUp() {
        driver = new GUIDriver();
        new NavigationBarComponent(driver).navigate();
        driver.browser().closeExtensionTab();
    }

    @AfterMethod
    protected void tearDown() {
        if (driver != null) driver.quitDriver();
    }

    @Test(description = "Submit the contact form with an uploaded file")
    public void submitContactUsForm() {
        new NavigationBarComponent(driver).clickOnContactUsButton()
                .verifyFormVisible()
                .fillForm(
                        contactData.getJsonData("name"),
                        contactData.getJsonData("email"),
                        contactData.getJsonData("subject"),
                        contactData.getJsonData("message"))
                .uploadFile(contactData.getJsonData("uploadPath"))
                .submit()
                .verifySubmitted(contactData.getJsonData("successMessage"))
                .clickHome()
                .verifyHomePageLabel();
    }

    @Test(description = "Open the published test cases page")
    public void openTestCasesPage() {
        TestCasesPage page = new NavigationBarComponent(driver).clickOnTestCasesButton();
        page.verifyPageOpened();
    }

    @Test(description = "Remove a product and verify the cart is empty")
    public void removeLastProductFromCart() {
        String productName = cartData.getJsonData("product1.name");
        new ProductsPage(driver)
                .navigate()
                .clickOnViewProduct(productName)
                .addToCartWithQuantity("1")
                .clickViewCart()
                .verifyProductDetailsOnCart(
                        productName,
                        cartData.getJsonData("product1.price"),
                        cartData.getJsonData("product1.quantity"),
                        cartData.getJsonData("product1.total"))
                .removeProduct(productName)
                .verifyProductRemoved(productName)
                .verifyCartEmpty();
    }

    @Test(description = "Add a product with a non-default quantity")
    public void addProductWithQuantityFour() {
        String productName = cartData.getJsonData("product1.name");
        new ProductsPage(driver)
                .navigate()
                .clickOnViewProduct(productName)
                .addToCartWithQuantity("4")
                .clickViewCart()
                .verifyProductDetailsOnCart(
                        productName,
                        cartData.getJsonData("product1.price"),
                        "4",
                        cartData.getJsonData("product1.quantityFourTotal"));
    }
}
