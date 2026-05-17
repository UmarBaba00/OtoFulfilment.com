package PurchaseOrder;

import java.time.Duration;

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

public class AddPurchaseOrder extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToPurchaseOrdersTab();
	}

	public String addPurchaseOrder() throws Exception {

		String purchaseOrderNumber = null;


		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// 1. Clicking on Add Supplier Button
			System.out.println("Clicking on Add Purchase Order Button");
			WebElement createBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("create-po-button")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", createBtn);
			Thread.sleep(500);
			createBtn.click();

			Thread.sleep(2000);

			// Handle popup window
			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// 2 Clicking on Location Dropdown 
			System.out.println("Select Location Dropdown");
			WebElement locationDP = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("locationId-select-rw")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", locationDP);
			locationDP.click();

			System.out.println("Selecting Country");
			WebElement selectLocation = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("option-17")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", selectLocation);
			Thread.sleep(500);
			selectLocation.click();

			// 3 Clicking on Supplier Dropdown 
			System.out.println("Select Supplier Dropdown");
			WebElement supplierDP = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("supplierId-select-rw")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", supplierDP);
			supplierDP.click();

			System.out.println("Selecting Country");
			WebElement supplierName = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("option-4")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", supplierName);
			Thread.sleep(500);
			supplierName.click();

			// 4 Search Product Using SKU
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Searching Product Using SKU...");

			WebElement searchProduct = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("product-search-input")
					));
			searchProduct.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			searchProduct.sendKeys("SKU-");

			// 4.1 Click First ADD Button
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking Add Button");
			WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("product-search-button-add")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addBtn);
			Thread.sleep(500);
			addBtn.click();

			Thread.sleep(2000);

			// 4.2 Selecting Batch
			System.out.println("Select Product Batch Dropdown");
			WebElement batchDP = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("items.0.batchId-select-rw")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", batchDP);
			batchDP.click();

			System.out.println("Selecting Batch");
			WebElement batch = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("option-0")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", batch);
			Thread.sleep(500);
			batch.click();

			// 4.3 Enter Product Quantity
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Product Quantity");
			WebElement productQuantity = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("quantity-input-0")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", productQuantity);
			productQuantity.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			productQuantity.sendKeys("10");

			// 5 Click on Create Button
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking Create Button");
			WebElement finalCreateButton = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("submit-create-po-button")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", finalCreateButton);
			Thread.sleep(500);
			finalCreateButton.click();

			// 6 Verify success message
			WebElement successMsg = wait.until(
					ExpectedConditions.presenceOfElementLocated(
							By.xpath("//div[contains(text(),'Purchase Order created successfully!')]")));

			String actualMsg = successMsg.getText().trim();
			String expectedMsg = "Purchase Order created successfully!";

			Assert.assertEquals(actualMsg, expectedMsg, "Success message mismatch!");

			System.out.println("Purchase Order created successfully!. Message displayed: " + actualMsg);

			// 7. Capture Purchase Order Number from first row and highlight it
			Thread.sleep(6000);
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			WebElement firstRowPONumber = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.xpath("//div[@role='row' and @data-rowindex='0']//div[@data-field='poNumber']")
							)
					);

			// Highlight the element (yellow background + red border)
			JavascriptExecutor js = (JavascriptExecutor) driver;
			js.executeScript(
					"arguments[0].setAttribute('style', 'background: yellow; border: 2px solid red;');",
					firstRowPONumber
					);
			Thread.sleep(1000);
			purchaseOrderNumber = firstRowPONumber.getText().trim();
			System.out.println("New Purchase Order Number: " + purchaseOrderNumber);


		} catch (Exception e) {
			System.err.println("Error during purchase order creation: " + e.getMessage());
		}
		return purchaseOrderNumber;
	}

	@Test(priority = 0)
	public void addPurchaseOrderTest() throws Exception {
		String poNumber = addPurchaseOrder();
		System.out.println("Returned PO Number in Test: " + poNumber);
		Assert.assertNotNull(poNumber, "Purchase Order Number should not be null");
	}
}