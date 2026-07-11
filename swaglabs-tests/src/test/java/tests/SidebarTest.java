package tests;

import base.BaseTest;
import config.EnvConfig;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.SidebarPage;

import java.util.HashMap;
import java.util.Map;

public class SidebarTest extends BaseTest {

    private SidebarPage loginAndGetSidebar() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(EnvConfig.getStandardUsername(), EnvConfig.getPassword());
        return new SidebarPage(driver);
    }

    // open dashboard using the menu icon
    @Test
    public void menuIconOpensDashboard() {
        SidebarPage sidebar = loginAndGetSidebar();
        Assert.assertFalse(sidebar.isOpen(), "Sidebar shouldn't be open right after login");

        sidebar.open();
        Assert.assertTrue(sidebar.isOpen(), "Sidebar should be open after clicking the menu icon");
    }

    // close dashboard using the X button
    @Test
    public void xButtonClosesDashboard() {
        SidebarPage sidebar = loginAndGetSidebar();
        sidebar.open();
        Assert.assertTrue(sidebar.isOpen(), "Sanity check that it actually opened first");

        sidebar.closeWithXButton();
        Assert.assertFalse(sidebar.isOpen(), "Sidebar should be closed after clicking the X");
    }

    // close dashboard using the ESC key
    @Test
    public void escKeyClosesDashboard() {
        SidebarPage sidebar = loginAndGetSidebar();
        sidebar.open();

        sidebar.closeWithEscapeKey();
        Assert.assertFalse(sidebar.isOpen(), "Sidebar should be closed after pressing ESC");
    }

    // close dashboard by clicking outside it
    @Test
    public void clickingOutsideClosesDashboard() {
        SidebarPage sidebar = loginAndGetSidebar();
        sidebar.open();

        sidebar.closeByClickingOutside();
        Assert.assertFalse(sidebar.isOpen(), "Sidebar should be closed after clicking the overlay");
    }


    @Test
    public void dashboardWorksOnSmallerScreen() {
        Map<String, Object> deviceMetrics = new HashMap<>();
        deviceMetrics.put("width", 500);
        deviceMetrics.put("height", 800);
        deviceMetrics.put("deviceScaleFactor", 1);
        deviceMetrics.put("mobile", false);
        ((ChromeDriver) driver).executeCdpCommand("Emulation.setDeviceMetricsOverride", deviceMetrics);

        try {
            SidebarPage sidebar = loginAndGetSidebar();
            sidebar.open();
            Assert.assertTrue(sidebar.isOpen(), "Sidebar should still open on a narrow viewport");

            sidebar.closeWithXButtonViaJs();
            Assert.assertFalse(sidebar.isOpen(), "Sidebar should still close on a narrow viewport");
        } finally {
            // put the viewport back so this doesn't bleed into anything else
            ((ChromeDriver) driver).executeCdpCommand("Emulation.clearDeviceMetricsOverride", new HashMap<>());
        }
    }
}