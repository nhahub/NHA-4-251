package pages;

import constants.AppConstants;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

// covers the single-product view opened from the Products page (inventory-item.html)
public class ProductDetailsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By detailsName = By.className("inventory_details_name");
    private final By detailsDesc = By.className("inventory_details_desc");
    private final By detailsPrice = By.className("inventory_details_price");
    private final By backButton = By.id("back-to-products");

    public ProductDetailsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, AppConstants.DEFAULT_TIMEOUT);
    }


    public boolean isFullyRendered() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(detailsName)) != null
                && !driver.findElements(detailsDesc).isEmpty()
                && !driver.findElements(detailsPrice).isEmpty();
    }

    public String getProductName() {
        return driver.findElement(detailsName).getText();
    }

    public void clickBackToProducts() {
        wait.until(ExpectedConditions.elementToBeClickable(backButton)).click();
    }
}