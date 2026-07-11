package tests;

import base.BaseTest;
import config.EnvConfig;
import constants.AppConstants;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;

// claude negative login paths: invalid username,
// invalid password, locked_out_user, and empty required fields
public class LoginNegativeTest extends BaseTest {

    // invalid username, valid password
    @Test
    public void invalidUsernameShowsErrorAndStaysOnLoginPage() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("user", EnvConfig.getPassword());

        Assert.assertTrue(loginPage.isErrorShown(), "An error message should appear for an invalid username");
        Assert.assertEquals(loginPage.getErrorText(), AppConstants.ERROR_CREDENTIALS_MISMATCH);
        Assert.assertTrue(loginPage.isLoaded(), "User should remain on the login page");
    }

    // valid username, invalid password
    @Test
    public void invalidPasswordShowsErrorAndStaysOnLoginPage() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(EnvConfig.getStandardUsername(), "0000000000");

        Assert.assertTrue(loginPage.isErrorShown(), "An error message should appear for an invalid password");
        Assert.assertEquals(loginPage.getErrorText(), AppConstants.ERROR_CREDENTIALS_MISMATCH);
        Assert.assertTrue(loginPage.isLoaded(), "User should remain on the login page");
    }

    // TC04 - locked_out_user must be rejected with the specific lockout message,
    // and no session should be created (verified by hitting inventory.html directly)
    @Test
    public void lockedOutUserIsRejectedWithDescriptiveError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(EnvConfig.getLockedOutUsername(), EnvConfig.getPassword());

        Assert.assertTrue(loginPage.isErrorShown(), "An error message should appear for locked_out_user");
        Assert.assertEquals(loginPage.getErrorText(), AppConstants.ERROR_LOCKED_OUT);
        Assert.assertTrue(loginPage.isLoaded(), "User should remain on the login page");

        // confirm no session was actually created - jumping straight to an
        // authenticated page should bounce back to login, not load it
        driver.get(BASE_URL + AppConstants.INVENTORY_PATH);
        Assert.assertEquals(driver.getCurrentUrl(), BASE_URL,
                "Should not be able to reach inventory.html - no session should exist for a locked out user");
    }

    // both fields empty
    @Test
    public void emptyUsernameAndPasswordShowsError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("", "");

        Assert.assertTrue(loginPage.isErrorShown(), "An error message should appear when both fields are empty");
        Assert.assertEquals(loginPage.getErrorText(), AppConstants.ERROR_USERNAME_REQUIRED,
                "Username is validated first, so this should be the username-required message");
    }

    //username filled, password left empty
    @Test
    public void emptyPasswordShowsError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(EnvConfig.getStandardUsername(), "");

        Assert.assertTrue(loginPage.isErrorShown(), "An error message should appear when password is empty");
        Assert.assertEquals(loginPage.getErrorText(), AppConstants.ERROR_PASSWORD_REQUIRED);
    }
}