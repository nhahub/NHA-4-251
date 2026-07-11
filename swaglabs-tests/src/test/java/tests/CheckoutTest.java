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

//full checkout journey from cart to confirmation
public class CheckoutTest extends BaseTest {

    private static final String PRODUCT = AppConstants.ALL_PRODUCTS[0];

    @Test
    public void standardUserCanCompleteCheckout() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(EnvConfig.getStandardUsername(), EnvConfig.getPassword());

        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.addProductToCart(PRODUCT);
        inventoryPage.goToCart();

        CartPage cartPage = new CartPage(driver);
        Assert.assertEquals(cartPage.getItemCount(), 1);
        cartPage.clickCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillCheckoutInfo("Test", "User", "12345");
        Assert.assertFalse(checkoutPage.hasStepOneError(), "Valid info shouldn't trigger a validation error");


        String total = checkoutPage.getSummaryTotalText();
        Assert.assertTrue(total.contains("Total"), "Order summary should show a total line");

        checkoutPage.clickFinish();

        String confirmationMsg = checkoutPage.getConfirmationMessage();
        Assert.assertEquals(confirmationMsg, "Thank you for your order!");
    }
}
