package tests;

import base.BaseTest;
import config.EnvConfig;
import constants.AppConstants;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.InventoryPage;
import pages.LoginPage;


public class AddRemoveAllProductsTest extends BaseTest {

    private static final String[] ALL_PRODUCTS = AppConstants.ALL_PRODUCTS;

    @DataProvider(name = "allProducts")
    public Object[][] allProducts() {
        Object[][] data = new Object[ALL_PRODUCTS.length][1];
        for (int i = 0; i < ALL_PRODUCTS.length; i++) {
            data[i][0] = ALL_PRODUCTS[i];
        }
        return data;
    }

    private InventoryPage login() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(EnvConfig.getStandardUsername(), EnvConfig.getPassword());
        return new InventoryPage(driver);
    }

    // adding a single product updates the badge and flips the button
    // to "Remove". runs once per product so a broken product is easy to spot.
    @Test(dataProvider = "allProducts")
    public void addingProductUpdatesBadgeAndButton(String productName) {
        InventoryPage inventoryPage = login();

        inventoryPage.addProductToCart(productName);

        Assert.assertEquals(inventoryPage.getCartCount(), 1,
                "Cart badge should show 1 after adding " + productName);
        Assert.assertTrue(inventoryPage.isProductInCart(productName),
                "Button for " + productName + " should say Remove after adding it");
    }

    // removing a single product (via the inventory page button, not
    // the cart page) puts the badge and button back to their empty-cart state
    @Test(dataProvider = "allProducts")
    public void removingProductUpdatesBadgeAndButton(String productName) {
        InventoryPage inventoryPage = login();
        inventoryPage.addProductToCart(productName);

        inventoryPage.removeProductFromCart(productName);

        Assert.assertEquals(inventoryPage.getCartCount(), 0,
                "Cart badge should be gone after removing " + productName);
        Assert.assertFalse(inventoryPage.isProductInCart(productName),
                "Button for " + productName + " should say Add to cart again after removing it");
    }

    //"click Add to Cart on all products" as written in the sheet
    @Test
    public void addingAllProductsAtOnceUpdatesBadgeToSix() {
        InventoryPage inventoryPage = login();

        for (String product : ALL_PRODUCTS) {
            inventoryPage.addProductToCart(product);
        }

        Assert.assertEquals(inventoryPage.getCartCount(), ALL_PRODUCTS.length,
                "Cart badge should reflect all " + ALL_PRODUCTS.length + " products");

        inventoryPage.goToCart();
        CartPage cartPage = new CartPage(driver);
        Assert.assertEquals(cartPage.getItemCount(), ALL_PRODUCTS.length,
                "Cart page should list all " + ALL_PRODUCTS.length + " products");
    }

    //"click Remove on all items" as written in the sheet
    @Test
    public void removingAllProductsAtOnceEmptiesCart() {
        InventoryPage inventoryPage = login();

        for (String product : ALL_PRODUCTS) {
            inventoryPage.addProductToCart(product);
        }
        for (String product : ALL_PRODUCTS) {
            inventoryPage.removeProductFromCart(product);
        }

        Assert.assertEquals(inventoryPage.getCartCount(), 0, "Cart badge should be gone after removing everything");

        inventoryPage.goToCart();
        CartPage cartPage = new CartPage(driver);
        Assert.assertEquals(cartPage.getItemCount(), 0, "Cart page should be empty after removing everything");
    }
}