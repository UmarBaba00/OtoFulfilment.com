package Marketplace;

import java.time.Duration;
import java.util.List;
import java.util.Random;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class EditConfigShopify extends BaseTest {

	// Class level variables to store entered values
	String latestMarketplaceName;
	int randomMaxListed;
	int randomStockBuffer;
	String randomEndDate;
	String randomSyncDate;

	@Test(priority = 0)
	public void editShopifyMarketplace() throws Exception {
		
		util.login();
		util.NavigateToMarketplaceTab();
		
		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// Initialize helper class for integration
			ShopifyMarketplaceIntegration marketplaceIntegrationHelper = new ShopifyMarketplaceIntegration();
			marketplaceIntegrationHelper.driver = this.driver;
			marketplaceIntegrationHelper.wait = this.wait;
			marketplaceIntegrationHelper.util = this.util;

			// Get a random Integration Name
			String randomIntegrationName = marketplaceIntegrationHelper.integrateMarketplace();
			System.out.println("The Integration Name is: " + randomIntegrationName);

			if (randomIntegrationName == null) {
				System.out.println("No IntegrationName found. Canceling Edit form...");
				Assert.fail("No Shopify Marketplace found. Test aborted after canceling the edit form.");
				return;
			}

			Thread.sleep(5000); // Give table time to load

			boolean found = false;

			while (true) {
				// Get all visible rows in the current page
				List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
						By.xpath("//div[@role='row' and @data-rowindex]")
						));

				for (WebElement row : rows) {
					String rowIndex = row.getAttribute("data-rowindex");

					// Find Integration Name cell in the row
					WebElement integrationNameCell = row.findElement(
							By.xpath(".//div[@role='gridcell' and @data-field='name']")
							);

					String integrationNameText = integrationNameCell.getText().trim();
					System.out.println("Checking row " + rowIndex + " with name: " + integrationNameText);

					if (integrationNameText.equalsIgnoreCase(randomIntegrationName)) {
						found = true;

						// Scroll horizontally to make Edit icon visible
						System.out.println("Scrolling right to reveal Edit icon...");
						WebElement tableContainer = driver.findElement(
								By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]")
								);
						((JavascriptExecutor) driver).executeScript(
								"arguments[0].scrollLeft = arguments[0].scrollWidth", tableContainer
								);

						// Click the Edit Icon inside the same row
						WebElement editIcon = row.findElement(
								By.xpath(".//button[starts-with(@id, 'integration-edit-button-')]")
								);
						((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", editIcon);
						Thread.sleep(500);
						editIcon.click();
						System.out.println("Clicked Edit icon for: " + integrationNameText);
						break;
					}
				}

				if (found) break;

				// Handle Pagination - look for next button
				List<WebElement> nextButtons = driver.findElements(By.xpath("//button[@aria-label='Go to next page']"));
				if (nextButtons.isEmpty()) {
					System.out.println("No pagination button found — exiting loop.");
					break;
				}

				WebElement nextButton = nextButtons.get(0);
				if (!nextButton.isEnabled()) {
					System.out.println("Reached last page — Integration not found.");
					break;
				}

				System.out.println("Going to next page...");
				((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nextButton);
				nextButton.click();
				Thread.sleep(4000); // Wait for next page rows to load
			}

			if (!found) {
				Assert.fail("Integration with name '" + randomIntegrationName + "' not found in any page.");
			}

			// Switch to popup window
			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}


			System.out.println("Selecting Status Checkbox");
			// Wait for the checkbox to be present in DOM
			WebElement statusCheckbox = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("status")
					));
			// Scroll it into view
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", statusCheckbox);
			Thread.sleep(500);
			// Click using JavaScript (bypasses overlay or hidden input)
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", statusCheckbox);
			System.out.println("Status Checkbox selected successfully");


			Random random = new Random();
			randomMaxListed = random.nextInt(500) + 1;
			randomStockBuffer = random.nextInt(50) + 1;
			randomEndDate = String.format("%02d/%02d/2025", random.nextInt(12) + 1, random.nextInt(28) + 1);
			randomSyncDate = String.format("%02d/%02d/2025", random.nextInt(12) + 1, random.nextInt(28) + 1);


			// Name
			System.out.println("Entering Values in Name Input Field");
			Thread.sleep(2000);
			WebElement nameInputfield = wait.until(ExpectedConditions.elementToBeClickable(By.id("name")));

			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nameInputfield);
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", nameInputfield);

			String existingName = nameInputfield.getAttribute("value");

			String baseName = existingName.contains("_") ?
					existingName.substring(0, existingName.indexOf("_")) : existingName;

			latestMarketplaceName = baseName + "_" + (int)(Math.random() * 1000);

			nameInputfield.sendKeys(Keys.CONTROL, "a", Keys.BACK_SPACE);
			nameInputfield.sendKeys(latestMarketplaceName);

			System.out.println("Updated Marketplace Name: " + latestMarketplaceName);

			// Max Listed
			WebElement maxListedInputfield = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("maxListed")));
			maxListedInputfield.click();
			maxListedInputfield.sendKeys(Keys.CONTROL, "a", Keys.BACK_SPACE);
			maxListedInputfield.sendKeys(String.valueOf(randomMaxListed));

			// Stock Buffer
			WebElement stockBufferInputfield = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("stockBuffer")));
			stockBufferInputfield.click();
			stockBufferInputfield.sendKeys(Keys.CONTROL, "a", Keys.BACK_SPACE);
			stockBufferInputfield.sendKeys(String.valueOf(randomStockBuffer));

			// Inventory End Date
			WebElement dateField = wait.until(ExpectedConditions.elementToBeClickable(By.id("sections-inventory-endWhen")));
			dateField.click();
			dateField.sendKeys(Keys.CONTROL, "a", Keys.BACK_SPACE);
			dateField.sendKeys(randomEndDate);

			// Inventory Sync Date
			WebElement inventorySyncDateField = wait.until(ExpectedConditions.elementToBeClickable(By.id("sections-inventory-inventorySyncDate")));
			inventorySyncDateField.click();
			inventorySyncDateField.sendKeys(Keys.CONTROL, "a", Keys.BACK_SPACE);
			inventorySyncDateField.sendKeys(randomSyncDate);

			//FBA Checkbox
			System.out.println("Selecting FBA Checkbox");
			WebElement fbaEnabledCheckbox =  wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("listingsEnabled")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", fbaEnabledCheckbox);
			Thread.sleep(500);
			// Click using JavaScript (bypasses overlay or hidden input)
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", fbaEnabledCheckbox);
			System.out.println("FBA Enabled Checkbox selected successfully");

			//SKU Mapping Checkbox
			System.out.println("Selecting SKU Mapping Checkbox");
			WebElement skuMappingCheckbox = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("//input[@id='enable-auto-map-skus']")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", skuMappingCheckbox);
			Thread.sleep(500);
			// Click using JavaScript (bypasses overlay or hidden input)
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", skuMappingCheckbox);
			System.out.println("SKU Mapping Checkbox selected successfully");

			//Save and Close button
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking on Save and Close Button");
			WebElement saveAndCloseBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("shopify-config-button-save-close")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", saveAndCloseBtn);
			saveAndCloseBtn.click();

			// Verify success message
			WebElement successMsg = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("//div[contains(@class,'MuiAlert-message')]")
					));
			String successText = successMsg.getText().trim();

			String expectedMsg = "Integration configuration updated successfully!";
			Assert.assertEquals(successText, expectedMsg, 
					"Success message mismatch! Expected: " + expectedMsg + " but Found: " + successText);

			// Print success message if assertion passes
			System.out.println("Shopify marketplace updated successfully. Message displayed: " + successText);

			// Switch back to the main window
			driver.switchTo().window(mainWindowHandle);
			Thread.sleep(6000);

		} catch (Exception e) {
			e.printStackTrace();
			Assert.fail("Error during shopify marketplace integration: " + e.getMessage());
		}
	}
	
	
	@Test(priority = 1)
	public void verifyEditConfigUpdatedValues() throws InterruptedException {
		//Again find the Latest Editable Shopify Marketplace open edit form and verify the values
		Thread.sleep(5000); // Give table time to load

		boolean found = false;

		while (true) {
			// Get all visible rows in the current page
			List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
					By.xpath("//div[@role='row' and @data-rowindex]")
					));

			for (WebElement row : rows) {
				String rowIndex = row.getAttribute("data-rowindex");

				// Find Integration Name cell in the row
				WebElement integrationNameCell = row.findElement(
						By.xpath(".//div[@role='gridcell' and @data-field='name']")
						);

				String integrationNameText = integrationNameCell.getText().trim();
				System.out.println("Checking row " + rowIndex + " with name: " + integrationNameText);

				if (integrationNameText.equalsIgnoreCase(latestMarketplaceName)) {
					found = true;

					// Scroll horizontally to make Edit icon visible
					System.out.println("Scrolling right to reveal Edit icon...");
					WebElement tableContainer = driver.findElement(
							By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]")
							);
					((JavascriptExecutor) driver).executeScript(
							"arguments[0].scrollLeft = arguments[0].scrollWidth", tableContainer
							);

					// Click the Edit Icon inside the same row
					WebElement editIcon = row.findElement(
							By.xpath(".//button[starts-with(@id, 'integration-edit-button-')]")
							);
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", editIcon);
					Thread.sleep(500);
					editIcon.click();
					System.out.println("Clicked Edit icon for: " + integrationNameText);
					break;
				}
			}

			if (found) break;

			// Handle Pagination - look for next button
			List<WebElement> nextButtons = driver.findElements(By.xpath("//button[@aria-label='Go to next page']"));
			if (nextButtons.isEmpty()) {
				System.out.println("No pagination button found — exiting loop.");
				break;
			}

			WebElement nextButton = nextButtons.get(0);
			if (!nextButton.isEnabled()) {
				System.out.println("Reached last page — Integration not found.");
				break;
			}

			System.out.println("Going to next page...");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nextButton);
			nextButton.click();
			Thread.sleep(4000); // Wait for next page rows to load
		}

		if (!found) {
			Assert.fail("Integration with name '" + latestMarketplaceName + "' not found in any page.");
		}

		// Switch to popup window
		String mainWindowHandle1 = driver.getWindowHandle();
		for (String handle : driver.getWindowHandles()) {
			if (!handle.equals(mainWindowHandle1)) {
				driver.switchTo().window(handle);
				break;
			}
		}

		// Fetch values from input fields after reopening the Edit form
		  // Step 3: Wait for the Edit Form (Modal) to appear and verify the values
	    WebElement nameInputfield = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("name")));
	    System.out.println("Edit form modal opened successfully. Navigating to Name Input Field");

	    // Step 4: Read values from input fields
	    String actualName = nameInputfield.getAttribute("value");

	    WebElement maxListedInputfield = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("maxListed")));
	    String actualMaxListed = maxListedInputfield.getAttribute("value");

	    WebElement stockBufferInputfield = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("stockBuffer")));
	    String actualStockBuffer = stockBufferInputfield.getAttribute("value");

	    WebElement dateField = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("sections-inventory-endWhen")));
	    String actualEndDate = dateField.getAttribute("value");

	    WebElement inventorySyncDateField = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("sections-inventory-inventorySyncDate")));
	    String actualSyncDate = inventorySyncDateField.getAttribute("value");

	    // Step 5: Print and Verify with assertions
	    System.out.println("---- Verifying Updated Values ----");
	    System.out.println("Expected Marketplace Name: " + latestMarketplaceName + " | Actual: " + actualName);
	    System.out.println("Expected Max Listed: " + randomMaxListed + " | Actual: " + actualMaxListed);
	    System.out.println("Expected Stock Buffer: " + randomStockBuffer + " | Actual: " + actualStockBuffer);
	    System.out.println("Expected Inventory End Date: " + randomEndDate + " | Actual: " + actualEndDate);
	    System.out.println("Expected Inventory Sync Date: " + randomSyncDate + " | Actual: " + actualSyncDate);

	    Assert.assertEquals(actualName, latestMarketplaceName, "Marketplace Name mismatch!");
	    Assert.assertEquals(actualMaxListed, String.valueOf(randomMaxListed), "Max Listed mismatch!");
	    Assert.assertEquals(actualStockBuffer, String.valueOf(randomStockBuffer), "Stock Buffer mismatch!");
	    Assert.assertEquals(actualEndDate, randomEndDate, "Inventory End Date mismatch!");
	    Assert.assertEquals(actualSyncDate, randomSyncDate, "Inventory Sync Date mismatch!");

	    System.out.println("All updated values verified successfully!");
	}

}
