package tests;

import base.BaseTest;
import config.EnvConfig;
import constants.AppConstants;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CheckoutPage;
import pages.InventoryPage;
import pages.LoginPage;


public class CheckoutValidationTest extends BaseTest {

    private static final String PRODUCT = AppConstants.ALL_PRODUCTS[0];

    private void loginAndAddItemToCart() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(EnvConfig.getStandardUsername(), EnvConfig.getPassword());
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.addProductToCart(PRODUCT);
        inventoryPage.goToCart();
    }


    @Test
    public void emptyCartCannotProceedToCheckout() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(EnvConfig.getStandardUsername(), EnvConfig.getPassword());

        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.goToCart();

        CartPage cartPage = new CartPage(driver);
        Assert.assertEquals(cartPage.getItemCount(), 0, "Cart should be empty for this test");

        cartPage.clickCheckout();

        Assert.assertFalse(cartPage.getCurrentUrl().contains("checkout-step-one"),
                "Checkout should not proceed with an empty cart");
    }

    @Test
    public void emptyFirstNameShowsError() {
        loginAndAddItemToCart();
        CartPage cartPage = new CartPage(driver);
        cartPage.clickCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillCheckoutInfo("", "User", "12345");

        Assert.assertEquals(checkoutPage.getStepOneErrorText(), "Error: First Name is required");
    }

    @Test
    public void emptyLastNameShowsError() {
        loginAndAddItemToCart();
        CartPage cartPage = new CartPage(driver);
        cartPage.clickCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillCheckoutInfo("Test", "", "12345");

        Assert.assertEquals(checkoutPage.getStepOneErrorText(), "Error: Last Name is required");
    }

    @Test
    public void emptyZipShowsError() {
        loginAndAddItemToCart();
        CartPage cartPage = new CartPage(driver);
        cartPage.clickCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillCheckoutInfo("Test", "User", "");

        Assert.assertEquals(checkoutPage.getStepOneErrorText(), "Error: Postal Code is required");
    }

    @Test
    public void invalidZipFormatIsRejected() {
        loginAndAddItemToCart();
        CartPage cartPage = new CartPage(driver);
        cartPage.clickCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillCheckoutInfo("Test", "User", "abc!!");

        Assert.assertTrue(checkoutPage.hasStepOneError(),
                "Non-numeric zip should be rejected with a validation error");
    }
}
