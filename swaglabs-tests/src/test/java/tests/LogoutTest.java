package tests;

import base.BaseTest;
import config.EnvConfig;
import constants.AppConstants;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.InventoryPage;
import pages.LoginPage;
import pages.SidebarPage;

// covers TC148-TC151, logging a standard_user out through the sidebar
public class LogoutTest extends BaseTest {

    private void login() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(EnvConfig.getStandardUsername(), EnvConfig.getPassword());
    }

    // TC148 - logout works correctly
    @Test
    public void logoutWorksCorrectly() {
        login();
        InventoryPage inventoryPage = new InventoryPage(driver);
        Assert.assertTrue(inventoryPage.isLoaded(), "Should be on the products page before logging out");

        SidebarPage sidebar = new SidebarPage(driver);
        sidebar.open();
        sidebar.clickLogout();

        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isLoaded(), "Should be back on the login form after logging out");
    }

    // redirect to login page specifically (URL check, TC148 already covers
    // the form being usable again)
    @Test
    public void logoutRedirectsToLoginUrl() {
        login();
        SidebarPage sidebar = new SidebarPage(driver);
        sidebar.open();
        sidebar.clickLogout();

        Assert.assertEquals(driver.getCurrentUrl(), BASE_URL, "Logout should redirect to the login page URL");
    }

    //  the session actually ends, not just a URL/UI change. jumping straight
    // back to an authenticated page by typing the URL should bounce back to login
    // with the app's own "you can only access this when logged in" error
    @Test
    public void sessionEndsAfterLogout() {
        login();
        SidebarPage sidebar = new SidebarPage(driver);
        sidebar.open();
        sidebar.clickLogout();

        driver.get(BASE_URL + AppConstants.INVENTORY_PATH);

        Assert.assertEquals(driver.getCurrentUrl(), BASE_URL,
                "Should get bounced back to login when hitting inventory.html directly post-logout");

        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isErrorShown(),
                "App should show an error explaining the page needs a logged-in session");
    }

    // logout should complete quickly. same 2s threshold this suite already
    // uses for the other performance-flagged test cases
    @Test
    public void logoutCompletesWithinAcceptableTime() {
        login();
        SidebarPage sidebar = new SidebarPage(driver);
        sidebar.open();

        long start = System.currentTimeMillis();
        sidebar.clickLogout();

        new WebDriverWait(driver, AppConstants.DEFAULT_TIMEOUT)
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("login-button")));
        long elapsedMs = System.currentTimeMillis() - start;

        Assert.assertTrue(elapsedMs <= 2000, "Logout took " + elapsedMs + "ms, expected 2000ms or under");
    }
}