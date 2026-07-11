package tests;

import base.BaseTest;
import config.EnvConfig;
import constants.AppConstants;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.InventoryPage;
import pages.LoginPage;

//  login with valid standard_user creds
public class LoginTest extends BaseTest {

    @Test
    public void standardUserCanLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(EnvConfig.getStandardUsername(), EnvConfig.getPassword());

        InventoryPage inventoryPage = new InventoryPage(driver);
        Assert.assertTrue(inventoryPage.isLoaded(), "Should land on the products page after login");
        Assert.assertEquals(driver.getCurrentUrl(), BASE_URL + AppConstants.INVENTORY_PATH);
    }
}
