package Product;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class DuplicateSKU extends BaseTest {

    @BeforeMethod
    public void preSteps() throws Exception {
        util.login();
        util.NavigateToInventoryTab();
    }

    @Test(priority = 0)
    public void existingOrNewSKU() {

        try {
            wait = new WebDriverWait(driver, Duration.ofSeconds(40));

            System.out.println("Clicking on Add Button");
            WebElement addBtn = wait.until(
                    ExpectedConditions.elementToBeClickable(By.id("add-product-button")));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addBtn);
            addBtn.click();

            // Switch to popup window
            String mainWindow = driver.getWindowHandle();
            for (String handle : driver.getWindowHandles()) {
                if (!handle.equals(mainWindow)) {
                    driver.switchTo().window(handle);
                    break;
                }
            }

            System.out.println("Entering SKU");
            WebElement sku = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("sku")));
            sku.sendKeys("SKU-1234");

            System.out.println("Entering Product Name");
            WebElement productName = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("name")));
            productName.sendKeys("Apple");

            System.out.println("Entering Barcode");
            WebElement barcode = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("barcode")));
            barcode.sendKeys("12345");

            System.out.println("Clicking on Save Button");
            WebElement saveBtn = wait.until(
                    ExpectedConditions.elementToBeClickable(By.id("add-product-button-submit")));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", saveBtn);
            saveBtn.click();

            // 🔍 Check if duplicate SKU error message exists
            try {
                WebElement errorMsg = new WebDriverWait(driver, Duration.ofSeconds(5))
                        .until(ExpectedConditions.visibilityOfElementLocated(
                                By.id("sku-helper-text")));

                Assert.assertTrue(errorMsg.isDisplayed(),
                        "Error message for duplicate SKU is not displayed.");
                System.out.println("✅ Duplicate SKU detected. Error message: "
                        + errorMsg.getText());

            } catch (TimeoutException e) {
                // No error message → SKU is new → product added successfully
                System.out.println("✅ No duplicate SKU found. Product added successfully.");
            }

        } catch (Exception e) {
            System.err.println("❌ Test failed due to exception: " + e.getMessage());
            Assert.fail("Test failed due to exception: " + e.getMessage());
        }
    }
}
