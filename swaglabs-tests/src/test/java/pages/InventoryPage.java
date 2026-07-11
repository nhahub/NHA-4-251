package pages;

import constants.AppConstants;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.ArrayList;
import java.util.List;

public class InventoryPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By pageTitle = By.className("title");
    private final By inventoryItems = By.className("inventory_item");
    private final By itemName = By.className("inventory_item_name");
    private final By itemButton = By.cssSelector("button");
    private final By cartBadge = By.className("shopping_cart_badge");
    private final By cartLink = By.className("shopping_cart_link");

    private static final int EXPECTED_PRODUCT_COUNT = 6;

    public InventoryPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, AppConstants.DEFAULT_TIMEOUT);
    }

    public boolean isLoaded() {
        String title = wait.until(ExpectedConditions.visibilityOfElementLocated(pageTitle)).getText();
        return title.equalsIgnoreCase("Products");
    }


    public List<String> getAllProductNames() {
        List<String> names = new ArrayList<>();
        for (WebElement item : driver.findElements(inventoryItems)) {
            names.add(item.findElement(itemName).getText());
        }
        return names;
    }


    public void waitForAllTilesRendered() {
        wait.until(d -> driver.findElements(inventoryItems).size() == EXPECTED_PRODUCT_COUNT);
    }

    private WebElement findItemByName(String productName) {
        for (WebElement item : driver.findElements(inventoryItems)) {
            String name = item.findElement(itemName).getText();
            if (name.equalsIgnoreCase(productName)) {
                return item;
            }
        }
        throw new RuntimeException("Could not find product on the page: " + productName);
    }

    public boolean isProductInCart(String productName) {
        String buttonText = findItemByName(productName).findElement(itemButton).getText().trim();
        return buttonText.equalsIgnoreCase("Remove");
    }

    public void addProductToCart(String productName) {
        WebElement item = findItemByName(productName);
        WebElement button = item.findElement(itemButton);
        if (button.getText().trim().equalsIgnoreCase("Remove")) {
            throw new RuntimeException("Tried to add '" + productName
                    + "' but it's already in the cart (button already says Remove)");
        }
        button.click();
    }

    public void removeProductFromCart(String productName) {
        WebElement item = findItemByName(productName);
        WebElement button = item.findElement(itemButton);
        if (!button.getText().trim().equalsIgnoreCase("Remove")) {
            throw new RuntimeException("Tried to remove '" + productName
                    + "' but its button says '" + button.getText() + "', not 'Remove' - it isn't in the cart");
        }
        button.click();
    }

    // clicks the product's name to open its details page (inventory-item.html)
    public void openProductDetails(String productName) {
        WebElement item = findItemByName(productName);
        item.findElement(itemName).click();
    }

    public int getCartCount() {
        if (driver.findElements(cartBadge).isEmpty()) {
            return 0;
        }
        return Integer.parseInt(driver.findElement(cartBadge).getText());
    }

    public void goToCart() {
        driver.findElement(cartLink).click();
    }
}