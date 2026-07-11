package tests;

import base.BaseTest;
import config.EnvConfig;
import constants.AppConstants;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CheckoutPage;
import pages.InventoryPage;
import pages.LoginPage;
import pages.ProductDetailsPage;
import pages.SidebarPage;
import utils.PerformanceUtils;

public class PerformanceTest extends BaseTest {

    private static final long LOGIN_THRESHOLD_MS = 2000;
    private static final long PRODUCTS_RENDER_THRESHOLD_MS = 2000;
    private static final long PRODUCT_DETAILS_THRESHOLD_MS = 2000;
    private static final long BACK_NAV_THRESHOLD_MS = 2000;
    private static final long ADD_TO_CART_THRESHOLD_MS = 1000;
    private static final long LOGOUT_THRESHOLD_MS = 2000;
    private static final long CHECKOUT_STEP_THRESHOLD_MS = 2000;
    private static final long CHECKOUT_TOTAL_THRESHOLD_MS = 6000;

    // plain login used by every test - no timing assertion here,
    // it just needs to land on a fully rendered Products page and move on
    private InventoryPage loginOnly() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(EnvConfig.getPerformanceGlitchUsername(), EnvConfig.getPassword());
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.waitForAllTilesRendered();
        Assert.assertTrue(inventoryPage.isLoaded(), "Should land on the Products page after login");
        return inventoryPage;
    }

    // login-click to fully rendered Products page, known bug (actual: >3s).
    // this is the ONLY test that measures/asserts on login timing.
    @Test
    public void loginRedirectsToProductsPageWithinAcceptableTime() {
        LoginPage loginPage = new LoginPage(driver);
        PerformanceUtils stopwatch = new PerformanceUtils();

        stopwatch.start();
        loginPage.login(EnvConfig.getPerformanceGlitchUsername(), EnvConfig.getPassword());
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.waitForAllTilesRendered();
        long elapsed = stopwatch.stopAndLog("TC23 - login to rendered Products page", LOGIN_THRESHOLD_MS);

        Assert.assertTrue(inventoryPage.isLoaded(), "Should land on the Products page after login");
        Assert.assertTrue(elapsed <= LOGIN_THRESHOLD_MS,
                "Login-to-render took " + elapsed + "ms, expected <= " + LOGIN_THRESHOLD_MS + "ms");
    }

    // refreshing the Products page renders all 6 tiles within 2s, known bug (actual: >5s)
    @Test
    public void productsPageRendersAllTilesWithinAcceptableTimeOnRefresh() {
        InventoryPage inventoryPage = loginOnly();
        PerformanceUtils stopwatch = new PerformanceUtils();

        stopwatch.start();
        driver.navigate().refresh();
        inventoryPage.waitForAllTilesRendered();
        long elapsed = stopwatch.stopAndLog("TC130 - Products page refresh render", PRODUCTS_RENDER_THRESHOLD_MS);

        Assert.assertEquals(inventoryPage.getAllProductNames().size(), 6,
                "All 6 product tiles should be present after refresh");
        Assert.assertTrue(elapsed <= PRODUCTS_RENDER_THRESHOLD_MS,
                "Products page render took " + elapsed + "ms, expected <= " + PRODUCTS_RENDER_THRESHOLD_MS + "ms");
    }

    // opening a product's details page within 2s (currently passes on the real app)
    @Test
    public void productDetailsPageLoadsWithinAcceptableTime() {
        InventoryPage inventoryPage = loginOnly();
        PerformanceUtils stopwatch = new PerformanceUtils();

        stopwatch.start();
        inventoryPage.openProductDetails("Sauce Labs Backpack");
        ProductDetailsPage detailsPage = new ProductDetailsPage(driver);
        boolean rendered = detailsPage.isFullyRendered();
        long elapsed = stopwatch.stopAndLog("TC135 - product details page load", PRODUCT_DETAILS_THRESHOLD_MS);

        Assert.assertTrue(rendered, "Product details page should be fully rendered");
        Assert.assertTrue(elapsed <= PRODUCT_DETAILS_THRESHOLD_MS,
                "Product details load took " + elapsed + "ms, expected <= " + PRODUCT_DETAILS_THRESHOLD_MS + "ms");
    }

    // "Back to products" navigation within 2s, repeated 3 times as the sheet
    // specifies. Known bug (actual: >3s).
    @Test
    public void backNavigationCompletesWithinAcceptableTime() {
        InventoryPage inventoryPage = loginOnly();
        ProductDetailsPage detailsPage = new ProductDetailsPage(driver);
        PerformanceUtils stopwatch = new PerformanceUtils();

        long[] elapsedTimes = new long[3];
        for (int i = 0; i < 3; i++) {
            inventoryPage.openProductDetails("Sauce Labs Bike Light");
            detailsPage.isFullyRendered();

            stopwatch.start();
            detailsPage.clickBackToProducts();
            inventoryPage.waitForAllTilesRendered();
            elapsedTimes[i] = stopwatch.stopAndLog("TC140 - back nav (run " + (i + 1) + "/3)", BACK_NAV_THRESHOLD_MS);
        }

        for (int i = 0; i < elapsedTimes.length; i++) {
            Assert.assertTrue(elapsedTimes[i] <= BACK_NAV_THRESHOLD_MS,
                    "Back-nav run " + (i + 1) + " took " + elapsedTimes[i]
                            + "ms, expected <= " + BACK_NAV_THRESHOLD_MS + "ms");
        }
    }

//  Add to Cart button/badge responds within 1s (currently passes on the real app)
    @Test
    public void addToCartRespondsWithinAcceptableTime() {
        InventoryPage inventoryPage = loginOnly();
        String product = "Sauce Labs Bolt T-Shirt";
        PerformanceUtils stopwatch = new PerformanceUtils();

        stopwatch.start();
        inventoryPage.addProductToCart(product);
        new WebDriverWait(driver, AppConstants.DEFAULT_TIMEOUT)
                .until(d -> inventoryPage.isProductInCart(product) && inventoryPage.getCartCount() == 1);
        long elapsed = stopwatch.stopAndLog("TC145 - Add to Cart response", ADD_TO_CART_THRESHOLD_MS);

        Assert.assertTrue(elapsed <= ADD_TO_CART_THRESHOLD_MS,
                "Add to Cart response took " + elapsed + "ms, expected <= " + ADD_TO_CART_THRESHOLD_MS + "ms");
    }


    @Test
    public void logoutRedirectsAndClearsSessionWithinAcceptableTime() {
        InventoryPage inventoryPage = loginOnly();
        SidebarPage sidebar = new SidebarPage(driver);
        sidebar.open();

        PerformanceUtils stopwatch = new PerformanceUtils();
        LoginPage loginPage = new LoginPage(driver);

        stopwatch.start();
        sidebar.clickLogout();
        boolean loaded = loginPage.isLoaded();
        long elapsed = stopwatch.stopAndLog("TC153 - logout to login page render", LOGOUT_THRESHOLD_MS);

        Assert.assertTrue(loaded, "Should be back on the login form after logging out");
        Assert.assertTrue(elapsed <= LOGOUT_THRESHOLD_MS,
                "Logout took " + elapsed + "ms, expected <= " + LOGOUT_THRESHOLD_MS + "ms");

        // session-clearing check - jumping straight back to an authenticated page
        // should bounce to login with an error if the session was really ended
        driver.get(BASE_URL + AppConstants.INVENTORY_PATH);
        Assert.assertEquals(driver.getCurrentUrl(), BASE_URL,
                "Should get bounced back to login when hitting inventory.html directly post-logout");
        Assert.assertTrue(loginPage.isErrorShown(),
                "App should show an error explaining the session ended - known bug, currently fails");
    }

    // full checkout flow (cart -> step one -> step two -> confirmation),
    // each transition under 2s and the whole flow under 6s total. Currently passes.
    @Test
    public void fullCheckoutFlowCompletesWithinAcceptableTime() {
        InventoryPage inventoryPage = loginOnly();
        inventoryPage.addProductToCart("Sauce Labs Backpack");
        inventoryPage.goToCart();

        CartPage cartPage = new CartPage(driver);
        CheckoutPage checkoutPage = new CheckoutPage(driver);
        PerformanceUtils stopwatch = new PerformanceUtils();

        stopwatch.start();

        // cart -> step one
        PerformanceUtils stepWatch = new PerformanceUtils();
        stepWatch.start();
        cartPage.clickCheckout();
        checkoutPage.hasStepOneError(); // cheap presence check to confirm the page loaded
        long stepOneMs = stepWatch.stopAndLog("TC347 - cart to step one", CHECKOUT_STEP_THRESHOLD_MS);

        // step one -> step two (overview)
        stepWatch.start();
        checkoutPage.fillCheckoutInfo("Test", "User", "12345");
        String total = checkoutPage.getSummaryTotalText();
        long stepTwoMs = stepWatch.stopAndLog("TC347 - step one to step two", CHECKOUT_STEP_THRESHOLD_MS);

        // step two -> confirmation
        stepWatch.start();
        checkoutPage.clickFinish();
        String confirmation = checkoutPage.getConfirmationMessage();
        long stepThreeMs = stepWatch.stopAndLog("TC347 - step two to confirmation", CHECKOUT_STEP_THRESHOLD_MS);

        long totalMs = stopwatch.stopAndLog("TC347 - full checkout flow total", CHECKOUT_TOTAL_THRESHOLD_MS);

        Assert.assertTrue(total.contains("Total"), "Order summary should show a total line");
        Assert.assertEquals(confirmation, "Thank you for your order!");

        Assert.assertTrue(stepOneMs <= CHECKOUT_STEP_THRESHOLD_MS,
                "cart->step one took " + stepOneMs + "ms, expected <= " + CHECKOUT_STEP_THRESHOLD_MS + "ms");
        Assert.assertTrue(stepTwoMs <= CHECKOUT_STEP_THRESHOLD_MS,
                "step one->step two took " + stepTwoMs + "ms, expected <= " + CHECKOUT_STEP_THRESHOLD_MS + "ms");
        Assert.assertTrue(stepThreeMs <= CHECKOUT_STEP_THRESHOLD_MS,
                "step two->confirmation took " + stepThreeMs + "ms, expected <= " + CHECKOUT_STEP_THRESHOLD_MS + "ms");
        Assert.assertTrue(totalMs <= CHECKOUT_TOTAL_THRESHOLD_MS,
                "Full checkout flow took " + totalMs + "ms, expected <= " + CHECKOUT_TOTAL_THRESHOLD_MS + "ms");
    }
}