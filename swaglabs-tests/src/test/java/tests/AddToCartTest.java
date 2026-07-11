package tests;

import base.BaseTest;
import config.EnvConfig;
import constants.AppConstants;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.InventoryPage;
import pages.LoginPage;

// adding a specific product and badge count updating
public class AddToCartTest extends BaseTest {

    private static final String PRODUCT = AppConstants.ALL_PRODUCTS[0];

    @Test
    public void standardUserCanAddProductToCart() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(EnvConfig.getStandardUsername(), EnvConfig.getPassword());

        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.addProductToCart(PRODUCT);

        Assert.assertEquals(inventoryPage.getCartCount(), 1, "Cart badge should show 1 item");

        inventoryPage.goToCart();
        CartPage cartPage = new CartPage(driver);
        Assert.assertEquals(cartPage.getItemCount(), 1, "Cart page should list the added item");
    }
}
