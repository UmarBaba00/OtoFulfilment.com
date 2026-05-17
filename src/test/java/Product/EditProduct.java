package Product;

import java.time.Duration;
import java.util.Random;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class EditProduct extends BaseTest {

	// ✅ Class-level variables to store updated values
	String updatedSku;
	String updatedName;
	String updatedBarcode;
	String updatedDescription;
	String updatedCategory;
	String updatedPurchasePrice;
	String updatedRetailPrice;
	String updatedLocation;
	String updatedStockLevel;
	String updatedMinimumLevel;
	String updatedLength;
	String updatedWidth;
	String updatedHeight;
	String updatedWeight;

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToInventoryTab();
	}

	
	public String editProduct() throws Exception {
		
		String skuName = null;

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
			// 2. Scroll horizontally to make delete icon visible
			System.out.println("Scrolling right to reveal Edit icon");
			WebElement tableContainer = driver.findElement(By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]"));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth", tableContainer);

			// 3. Click on Edit Icon against the selected row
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

			// Generate random SKU
			updatedSku = "SKU-" + String.format("%05d", new Random().nextInt(100000));
			System.out.println("Generated SKU: " + updatedSku);
			
			// ✅ assign updatedSku to skuName
			skuName = updatedSku;
		
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Entering SKU");

			WebElement sku = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("sku")
					));

			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", sku);
			sku.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			sku.sendKeys(updatedSku);
			System.out.println("Product SKU entered: " + updatedSku);

			Thread.sleep(2000);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Product Name");
			WebElement productName = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("name")
					));
			productName.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedName = "Football";
			productName.sendKeys(updatedName);


			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Barcode");
			WebElement barcode = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("barcode")
					));
			barcode.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedBarcode = "123456";
			barcode.sendKeys(updatedBarcode);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Description");
			WebElement description = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("description")
					));
			description.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedDescription = "This is Testing Product";
			description.sendKeys(updatedDescription);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking on Category Dropdown");
			WebElement categoryDP = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("categoryId-select-rw")
					));
			categoryDP.click();

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Selecting Category");
			WebElement selectCategory = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("option-2")
					));
			selectCategory.click();
			updatedCategory = selectCategory.getText();

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Purchase Price");
			WebElement purchasePrice = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("purchase-price")
					));
			purchasePrice.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedPurchasePrice = "150";
			purchasePrice.sendKeys(updatedPurchasePrice);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Retail Price");
			WebElement retailPrice = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("retail-price")
					));
			retailPrice.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedRetailPrice = "100";
			retailPrice.sendKeys(updatedRetailPrice);

			// Product Packaging Details 
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Length");
			WebElement length = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("length")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", length);
			length.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedLength = "5";
			length.sendKeys(updatedLength);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Width");
			WebElement width = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("width")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", width);
			width.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedWidth = "10";
			width.sendKeys(updatedWidth);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Height");
			WebElement height = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("height")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", height);
			height.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedHeight = "10";
			height.sendKeys(updatedHeight);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Weight");
			WebElement weight = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("weight")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", weight);
			weight.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedWeight = "10";
			weight.sendKeys(updatedWeight);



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

			Thread.sleep(2000);
			// Verify Edit SKU in the Table
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Search Edit SKU");
			WebElement searchSKU = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.name("search")
					));
			searchSKU.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			searchSKU.sendKeys(updatedSku);

			//Open Edit Form Again
			// Scroll right and click Edit again
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Scrolling right to reveal Edit icon");
			WebElement tableContainer3 = driver.findElement(By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]"));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth", tableContainer3);

			Thread.sleep(2000);
			// 3. Click on Edit Icon against the selected row
			System.out.println("Clicking on Edit Icon for Searched SKU: ");
			WebElement editIconAgain = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("edit-row-0-button")
					));
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].click();", editIconAgain
					);


			// Switch to popup window again
			String mainWindowHandle2 = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle2)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// ✅ Fetch values from input fields after reopening the Edit form
			// SKU
			WebElement skuField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("sku"))
					);
			String actualSKU = skuField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", skuField);

			// Product Name
			WebElement productNameField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("name"))
					);
			String actualProductName = productNameField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", productNameField);

			// Barcode
			WebElement barcodeField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("barcode"))
					);
			String actualBarcode = barcodeField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", barcodeField);

			// Barcode
			WebElement decsriptionField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("description"))
					);
			String actualDescription = decsriptionField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", decsriptionField);

			// Category DP
			WebElement categoryDropdown = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("categoryId-select-rw"))
					);
			String actualCategoryValue = categoryDropdown.getText().trim();
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", categoryDropdown);

			// Purchase Price
			WebElement purchasePriceField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("purchase-price"))
					);
			String actualPurchasePrice = purchasePriceField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", purchasePriceField);

			// Retail Price
			WebElement retailPriceField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("retail-price"))
					);
			String actualRetailPrice = retailPriceField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", retailPriceField);

			// Length
			WebElement lengthField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("length"))
					);
			String actualLength = lengthField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", lengthField);

			// Width
			WebElement widthField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("width"))
					);
			String actualWidth = widthField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", widthField);

			// Height
			WebElement heightField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("height"))
					);
			String actualHeight = heightField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", heightField);

			// Weight
			WebElement weightField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("weight"))
					);
			String actualWeight = weightField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", weightField);


			// Step 5: Print and Verify with assertions
			System.out.println("---- Verifying Updated Values ----");
			System.out.println("Expected Product SKU: " + updatedSku + " | Actual: " + actualSKU);
			System.out.println("Expected Product Name: " + updatedName + " | Actual: " + actualProductName);
			System.out.println("Expected Barcode: " + updatedBarcode + " | Actual: " + actualBarcode);
			System.out.println("Expected Description: " + updatedDescription + " | Actual: " + actualDescription);
			System.out.println("Expected Category: " + updatedCategory + " | Actual: " + actualCategoryValue);
			System.out.println("Expected Purchase Price: " + updatedPurchasePrice + " | Actual: " + actualPurchasePrice);
			System.out.println("Expected Retail Price: " + updatedRetailPrice + " | Actual: " + actualRetailPrice);
			System.out.println("Expected Length: " + updatedLength + " | Actual: " + actualLength);
			System.out.println("Expected Width: " + updatedWidth + " | Actual: " + actualWidth);
			System.out.println("Expected Height: " + updatedHeight + " | Actual: " + actualHeight);
			System.out.println("Expected Weight: " + updatedWeight + " | Actual: " + actualWeight);


			// ✅ Compare with stored values
			System.out.println("---- Verifying All Saved Values ----");
			Assert.assertEquals(actualSKU, updatedSku, "SKU mismatch!");
			Assert.assertEquals(actualProductName, updatedName, "Product Name mismatch!");
			Assert.assertEquals(actualBarcode, updatedBarcode, "Barcode mismatch!");
			Assert.assertEquals(actualDescription, updatedDescription, "Description mismatch!");
			Assert.assertEquals(actualCategoryValue, updatedCategory, "Category mismatch!");
			Assert.assertEquals(actualPurchasePrice, updatedPurchasePrice, "Purchase Price mismatch!");
			Assert.assertEquals(actualRetailPrice, updatedRetailPrice, "Retail Price mismatch!");
			Assert.assertEquals(actualLength, updatedLength, "Length mismatch!");
			Assert.assertEquals(actualWidth, updatedWidth, "Width mismatch!");
			Assert.assertEquals(actualHeight, updatedHeight, "Height mismatch!");
			Assert.assertEquals(actualWeight, updatedWeight, "Weight mismatch!");

			System.out.println("✅ All updated Product values verified successfully!");


		} catch (Exception e) {
			System.err.println("Error during product edit: " + e.getMessage());
		}
		
		return skuName;
	}
	
	@Test(priority = 0)
	public void editProduct1() throws Exception {
		editProduct();
	}

}
