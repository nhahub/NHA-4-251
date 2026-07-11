package constants;

import java.time.Duration;

public final class AppConstants {

    private AppConstants() {
    }

    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(10);

    public static final String INVENTORY_PATH = "inventory.html";

    public static final String ERROR_LOCKED_OUT =
            "Epic sadface: Sorry, this user has been locked out.";
    public static final String ERROR_CREDENTIALS_MISMATCH =
            "Epic sadface: Username and password do not match any user in this service";
    public static final String ERROR_USERNAME_REQUIRED =
            "Epic sadface: Username is required";
    public static final String ERROR_PASSWORD_REQUIRED =
            "Epic sadface: Password is required";

    // all 6 products SauceDemo actually has on the inventory page
    public static final String[] ALL_PRODUCTS = {
            "Sauce Labs Backpack",
            "Sauce Labs Bike Light",
            "Sauce Labs Bolt T-Shirt",
            "Sauce Labs Fleece Jacket",
            "Sauce Labs Onesie",
            "Test.allTheThings() T-Shirt (Red)"
    };
}
