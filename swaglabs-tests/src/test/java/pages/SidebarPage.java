package pages;

import constants.AppConstants;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SidebarPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By burgerMenuButton = By.id("react-burger-menu-btn");
    private final By closeMenuButton = By.id("react-burger-cross-btn");
    private final By menuWrap = By.className("bm-menu-wrap");
    private final By menuOverlay = By.className("bm-overlay");
    private final By allItemsLink = By.id("inventory_sidebar_link");
    private final By aboutLink = By.id("about_sidebar_link");
    private final By logoutLink = By.id("logout_sidebar_link");
    private final By resetLink = By.id("reset_sidebar_link");

    public SidebarPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, AppConstants.DEFAULT_TIMEOUT);
    }

    private void retryClick(By locator) {
        WebDriverWait retryWait = new WebDriverWait(driver, AppConstants.DEFAULT_TIMEOUT);
        retryWait.ignoring(ElementNotInteractableException.class).until(webDriver -> {
            webDriver.findElement(locator).click();
            return true;
        });
    }

    public void open() {
        retryClick(burgerMenuButton);
        wait.until(webDriver -> "false".equals(webDriver.findElement(menuWrap).getAttribute("aria-hidden")));
    }

    public void closeWithXButton() {
        retryClick(closeMenuButton);
        waitUntilClosed();
    }

    public void closeWithXButtonViaJs() {
        WebElement closeButton = wait.until(ExpectedConditions.presenceOfElementLocated(closeMenuButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", closeButton);
        waitUntilClosed();
    }

    public void closeWithEscapeKey() {
        // the app listens for Escape on the whole document, so just send it to the body
        driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
        waitUntilClosed();
    }

    public void closeByClickingOutside() {
        // clicking the dark overlay area outside the menu panel closes it
        driver.findElement(menuOverlay).click();
        waitUntilClosed();
    }

    private void waitUntilClosed() {
        wait.until(webDriver -> {
            String ariaHidden = webDriver.findElement(menuWrap).getAttribute("aria-hidden");
            return ariaHidden == null || "true".equals(ariaHidden);
        });
    }


    public boolean isOpen() {
        String ariaHidden = driver.findElement(menuWrap).getAttribute("aria-hidden");
        return "false".equals(ariaHidden);
    }

    public void clickAllItems() {
        retryClick(allItemsLink);
    }

    public void clickAbout() {
        retryClick(aboutLink);
    }

    public void clickLogout() {
        retryClick(logoutLink);
    }

    public void clickReset() {
        retryClick(resetLink);
    }
}