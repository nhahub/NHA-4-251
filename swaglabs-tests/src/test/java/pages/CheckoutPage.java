package pages;

import constants.AppConstants;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;


public class CheckoutPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // step one - info form
    private final By firstNameInput = By.id("first-name");
    private final By lastNameInput = By.id("last-name");
    private final By zipInput = By.id("postal-code");
    private final By continueButton = By.id("continue");
    private final By stepOneError = By.cssSelector("[data-test='error']");

    // step two - overview
    private final By finishButton = By.id("finish");
    private final By summaryTotal = By.className("summary_total_label");

    // step three - complete
    private final By completeHeader = By.className("complete-header");

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, AppConstants.DEFAULT_TIMEOUT);
    }

    public void fillCheckoutInfo(String firstName, String lastName, String zip) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameInput)).sendKeys(firstName);
        driver.findElement(lastNameInput).sendKeys(lastName);
        driver.findElement(zipInput).sendKeys(zip);
        driver.findElement(continueButton).click();
    }

    public boolean hasStepOneError() {
        return !driver.findElements(stepOneError).isEmpty();
    }

    public String getStepOneErrorText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(stepOneError)).getText();
    }

    public String getSummaryTotalText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(summaryTotal)).getText();
    }

    public void clickFinish() {
        driver.findElement(finishButton).click();
    }

    public String getConfirmationMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(completeHeader)).getText();
    }
}
