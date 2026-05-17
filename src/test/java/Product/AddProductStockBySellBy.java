package Product;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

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

public class AddProductStockBySellBy extends BaseTest {

	String updatedDate;
	String updatedStockLevel;
	String updatedDue;
	String updatedMinimumLevel;

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToInventoryTab();
	}

	@Test()
	public void addProductStock_SellBy_Batch() throws Exception {

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// Call the helper method directly
			EditProduct editProductHelper = new EditProduct();
			editProductHelper.driver = this.driver; // share the same driver
			editProductHelper.wait = this.wait;
			editProductHelper.util = this.util;

			// Get the newly edited product sku
			String skuName = editProductHelper.editProduct();
			System.out.println("The SKU is: " + skuName); 

			// If no skuName was returned → click cancel and fail the test
			if (skuName == null) {
				System.out.println("No SKU found. Canceling Edit form...");
				Assert.fail("No enabled sku found. Test aborted after canceling the edit form.");
				return;
			}


			Thread.sleep(6000);

			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Navigating to Batching section");

			WebElement batchingSection = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.xpath("//h6[normalize-space()='Item Batching']")
							)
					);
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollIntoView({block:'center'});", batchingSection
					);

			// Verify Current Batch Type
			WebElement batchType = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.id("current-batch-type-indicator")
							)
					);

			String selectedBatchType = batchType.getText().trim();
			System.out.println("Selected Batch Type: " + selectedBatchType);

			// -------------------- IF PRIORITY --------------------
			if (selectedBatchType.equalsIgnoreCase("Priority")) {

				System.out.println("Priority batch type verified. Switching batch type first.");

				// Click Switch Batch Type button
				WebElement switchBatchTypeBtn = wait.until(
						ExpectedConditions.elementToBeClickable(
								By.id("switch-batch-type-button")));
				switchBatchTypeBtn.click();

				// Set Sell By Date (Current Date)
				LocalDate currentDate = LocalDate.now();
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
				String formattedDate = currentDate.format(formatter);

				WebElement sellByDatePopup = wait.until(
						ExpectedConditions.visibilityOfElementLocated(
								By.id("sell-by-date")));
				sellByDatePopup.click();
				sellByDatePopup.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
				sellByDatePopup.sendKeys(formattedDate);

				// Click SWITCH TYPE button
				WebElement switchTypeBtn = wait.until(
						ExpectedConditions.elementToBeClickable(
								By.id("batch-type-switch-save")));
				switchTypeBtn.click();

				System.out.println("Batch type successfully switched to Sell By");
			}

			// -------------------- IF SELL BY --------------------
			else if (selectedBatchType.equalsIgnoreCase("Sell By")) {

				System.out.println("Sell By batch type already selected. Proceeding to Edit.");
			}

			// -------------------- COMMON STEPS (EDIT ICON) --------------------

			Thread.sleep(6000);
			// Click Edit icon on default batch
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Clicking on edit icon against default batch");
			WebElement addBatchBtn = wait.until(
					ExpectedConditions.elementToBeClickable(By.id("add-batch-button"))
					);
			addBatchBtn.click();

			// Enter Batch Number (Optional)
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Entering Batch Number (Optional)");
			WebElement batchNumber = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("batch-number"))
					);
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", batchNumber);
			batchNumber.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			batchNumber.sendKeys("Testing Batch");

			// SellBy Date
			System.out.println("Entering future Sell By Date");

			// Calculate future date (e.g., 7 days from today)
			LocalDate futureDate = LocalDate.now().plusDays(2);

			// Use single M and d to avoid leading zeros
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
			String formattedFutureDate = futureDate.format(formatter);

			// Locate Sell By date field
			WebElement sellByDate = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("sell-by")));
			sellByDate.click();

			// Clear existing value and enter future date
			sellByDate.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			sellByDate.sendKeys(formattedFutureDate);

			// Remove leading zero from day (and month if needed)
			updatedDate = formattedFutureDate.replaceAll("^0", "")
					.replaceAll("/0", "/");

			System.out.println("Future Sell By Date entered: " + updatedDate);

			Thread.sleep(2000);


			// Enter Stock Level
			System.out.println("Entering Stock Level");
			WebElement stockLevel = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("stock-level")));
			stockLevel.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedStockLevel = "50";
			stockLevel.sendKeys(updatedStockLevel);

			Thread.sleep(2000);

			// Enter Due
			System.out.println("Entering Due");
			WebElement due = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("due")));
			due.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedDue = "10";
			due.sendKeys(updatedDue);

			Thread.sleep(2000);

			// Enter Minimum Level
			System.out.println("Entering Minimum Level");
			WebElement minLevel = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("minimum-level")));
			minLevel.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedMinimumLevel = "5";
			minLevel.sendKeys(updatedMinimumLevel);


			// Save batch
			WebElement createBtn = wait.until(
					ExpectedConditions.presenceOfElementLocated(By.id("batch-add-save"))
					);
			createBtn.click();
			System.out.println("Batch updated successfully");

			// Close main Edit Product form
			WebElement closeEditForm = wait.until(
					ExpectedConditions.presenceOfElementLocated(By.id("update-form-cancel"))
					);

			((JavascriptExecutor) driver).executeScript(
					"arguments[0].click();", closeEditForm
					);
			System.out.println("Edit Product form closed");

			// ----------------- SEARCH FOR UPDATED PRODUCT -----------------
			driver.navigate().refresh();
			Thread.sleep(3000);

			WebElement searchSKU = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("search")));
			searchSKU.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			searchSKU.sendKeys(skuName);
			System.out.println("Searched for updated SKU: " + skuName);

			// Scroll right and click Edit icon again
			WebElement tableContainer2 = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth", tableContainer2);

			WebElement editIconAgain = wait.until(ExpectedConditions.elementToBeClickable(By.id("edit-row-0-button")));
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", editIconAgain);

			// Switch to popup window
			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// ----------------- VERIFY SELL BY BATCH DATA -----------------

			//Sell By Date
			WebElement sellByDateField = wait.until(
			        ExpectedConditions.visibilityOfElementLocated(
			                By.xpath("//div[@role='gridcell' and @data-field='sellBy' " +
			                         "and normalize-space(text())='" + updatedDate + "']")));

			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollIntoView(true);", sellByDateField);

			String actualSellByDate = sellByDateField.getText().trim();

			// Remove leading zero from day (and month if needed)
			actualSellByDate = actualSellByDate.replaceAll("^0", "")
					.replaceAll("/0", "/");

			System.out.println(actualSellByDate);

			//Stock Level
			WebElement stockLevelField = wait.until(
			        ExpectedConditions.visibilityOfElementLocated(
			                By.xpath("//div[@role='gridcell' and @data-field='stockLevel' " +
			                         "and normalize-space(text())='" + updatedStockLevel + "']")));

			String actualStockLevel = stockLevelField.getText().trim();

			//Due
			WebElement dueField = wait.until(
			        ExpectedConditions.visibilityOfElementLocated(
			                By.xpath("//div[@role='gridcell' and @data-field='due' " +
			                         "and normalize-space(text())='" + updatedDue + "']")));

			String actualDue = dueField.getText().trim();

			//Minimum Level
			WebElement minimumLevelField = wait.until(
			        ExpectedConditions.visibilityOfElementLocated(
			                By.xpath("//div[@role='gridcell' and @data-field='minimumLevel' " +
			                         "and normalize-space(text())='" + updatedMinimumLevel + "']")));

			String actualMinimumLevel = minimumLevelField.getText().trim();

			System.out.println("Expected Sell By Date: " + updatedDate + " | Actual: " + actualSellByDate);
			System.out.println("Expected Stock Level: " + updatedStockLevel + " | Actual: " + actualStockLevel);
			System.out.println("Expected Due: " + updatedDue + " | Actual: " + actualDue);
			System.out.println("Expected Minimum Level: " + updatedMinimumLevel + " | Actual: " + actualMinimumLevel);


			Assert.assertEquals(actualSellByDate, updatedDate, "Sell By date mismatch!");
			Assert.assertEquals(actualStockLevel, updatedStockLevel, "Stock Level mismatch!");
			Assert.assertEquals(actualDue, updatedDue, "Due mismatch!");
			Assert.assertEquals(actualMinimumLevel, updatedMinimumLevel, "Minimum Level mismatch!");
			System.out.println("Sell By Batch data verified successfully for updated product: " + skuName);

		} catch (Exception e) {
			System.err.println("Error during edit product: " + e.getMessage());
		}
	}
}
