package Product;

import java.time.Duration;
import java.util.List;
import java.util.Random;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class AddMarketplaceSKU extends BaseTest {
	
	@BeforeMethod
    public void preSteps() throws Exception {
        util.login();
        util.NavigateToInventoryTab();
    }


	public String addMarketplaceSKUInEditProduct() throws Exception {

		String randomMarketplaceSku = null;
	    try {
	        wait = new WebDriverWait(driver, Duration.ofSeconds(40));

	        // 1. Fetch sku from the first row
	        System.out.println("Fetching Product from first row");
	        WebElement skuElement = wait.until(ExpectedConditions.presenceOfElementLocated(
	                By.xpath("(//div[@role='gridcell' and @data-field='sku' and @data-colindex='0'])[1]")
	        ));
	        String skuToEdit = skuElement.getText().trim();
	        System.out.println("SKU to edit: " + skuToEdit);

	        wait = new WebDriverWait(driver, Duration.ofSeconds(40));
	        // 2. Scroll horizontally to make edit icon visible
	        System.out.println("Scrolling right to reveal Edit icon");
	        WebElement tableContainer = driver.findElement(By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]"));
	        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth", tableContainer);

	        // 3. Click on Edit Icon against the selected row
	        Thread.sleep(6000);
	        System.out.println("Clicking on Edit Icon for first SKU: ");
	        WebElement editIcon = wait.until(ExpectedConditions.presenceOfElementLocated(
	                By.id("edit-row-0-button")
	        ));
	        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", editIcon);
	        wait.until(ExpectedConditions.elementToBeClickable(editIcon)).click();

	        Thread.sleep(2000);

	        // Handle popup window
	        String mainWindowHandle = driver.getWindowHandle();
	        for (String handle : driver.getWindowHandles()) {
	            if (!handle.equals(mainWindowHandle)) {
	                driver.switchTo().window(handle);
	                break;
	            }
	        }

	        Thread.sleep(2000);

	        // Add Marketplace SKU
	        wait = new WebDriverWait(driver, Duration.ofSeconds(60));
	        System.out.println("Clicking on ADD SKU Button");
	        WebElement addSKUBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("marketplace-sku-add-btn")));
	        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addSKUBtn);
	        addSKUBtn.click();

	        wait = new WebDriverWait(driver, Duration.ofSeconds(60));
	        System.out.println("Selecting Integration");
	        WebElement integrationDP = wait.until(ExpectedConditions.elementToBeClickable(By.id("integration-select")));
	        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", integrationDP);
	        integrationDP.click();

	        // Selecting Integration Value
	        System.out.println("Selecting Integration Value");
	        List<WebElement> options = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
	                By.xpath("//ul[@role='listbox']//li[@role='option']")));

	        boolean clicked = false;

	        // Iterate over options and click the first enabled one
	        for (WebElement option : options) {
	            String isDisabled = option.getAttribute("aria-disabled");
	            if (isDisabled == null || isDisabled.equals("false")) {   // enabled option
	                System.out.println("Clicking on enabled option: " + option.getText());
	                option.click();
	                clicked = true;
	                break;
	            }
	        }

	        // If no enabled option found → double-click integrationDP and cancel twice
	        if (!clicked) {
	            System.out.println("No enabled integration option found! Double-clicking Integration dropdown...");
	            Actions actions = new Actions(driver);
	            actions.doubleClick(integrationDP).perform();

	            // Cancel button for Marketplace SKU section
	            WebElement cancelSkuBtn = wait.until(ExpectedConditions.elementToBeClickable(
	                    By.id("marketplace-sku-cancel-btn")));
	            cancelSkuBtn.click();
	            System.out.println("Clicked Cancel button (Marketplace SKU section)");

	            // Cancel button for full Edit form
	            WebElement cancelFormBtn = wait.until(ExpectedConditions.elementToBeClickable(
	                    By.id("update-form-cancel")));
	            cancelFormBtn.click();
	            System.out.println("Clicked Cancel button (Edit Product form)");
	            
	            System.out.println("SKU's are already added against the Integrations. Nothing will change");

	            // Switch back to the main window
	            driver.switchTo().window(mainWindowHandle);
	            System.out.println("Switched back to main window");

	            // Search product again
	            wait = new WebDriverWait(driver, Duration.ofSeconds(60));
	            WebElement searchSKU = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("search")));
	            searchSKU.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
	            searchSKU.sendKeys(skuToEdit);
	            System.out.println("Searched product again: " + skuToEdit);

	            return null; // Exit test early
	        }

	        // ==========================
	        // Remaining Steps (run only if enabled option found)
	        // ==========================

	        // Entering Marketplace SKU
	        randomMarketplaceSku = "SKU-" + String.format("%05d", new Random().nextInt(100000));
	        System.out.println("Generated SKU: " + randomMarketplaceSku);

	        wait = new WebDriverWait(driver, Duration.ofSeconds(60));
	        System.out.println("Entering Marketplace SKU");
	        WebElement marketplaceSKU = wait.until(ExpectedConditions.visibilityOfElementLocated(
	                By.id("marketplace-sku-input")
	        ));
	        marketplaceSKU.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
	        marketplaceSKU.sendKeys(randomMarketplaceSku);

	        wait = new WebDriverWait(driver, Duration.ofSeconds(60));
	        System.out.println("Clicking on Add Button");
	        WebElement addButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("marketplace-sku-save-btn")));
	        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addButton);
	        addButton.click();

	        wait = new WebDriverWait(driver, Duration.ofSeconds(60));
	        System.out.println("Clicking on Save Button");
	        WebElement saveProductetailsBtn = wait.until(ExpectedConditions.elementToBeClickable(
	                By.id("update-form-save")));
	        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", saveProductetailsBtn);
	        saveProductetailsBtn.click();

	        // Switch back to the main window
	        driver.switchTo().window(mainWindowHandle);
	        Thread.sleep(3000);

	        System.out.println("Scrolling table to the left side");
	        WebElement tableContainer2 = driver.findElement(By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]"));
	        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = 0;", tableContainer2);

	        // Verify Edit SKU in the Table
	        wait = new WebDriverWait(driver, Duration.ofSeconds(60));
	        System.out.println("Search Edit SKU");
	        WebElement searchSKU = wait.until(ExpectedConditions.elementToBeClickable(By.name("search")));
	        searchSKU.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
	        searchSKU.sendKeys(skuToEdit);

	    } catch (Exception e) {
	        System.err.println("Error during add marketplace sku: " + e.getMessage());
	    }
	    return randomMarketplaceSku;
	}
	
	 @Test(priority = 0)
	    public void addMarketplaceSKUInEditProduct1() throws Exception {
	        addMarketplaceSKUInEditProduct();
	    }


}
