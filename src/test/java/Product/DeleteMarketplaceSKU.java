package Product;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class DeleteMarketplaceSKU extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToInventoryTab();
	}

	@Test(priority=0)
	public void deleteMarketplaceSku() throws Exception {

		try {

			// Call the helper method directly
			AddMarketplaceSKU addMarketplaceSkuHelper = new AddMarketplaceSKU();
			addMarketplaceSkuHelper.driver = this.driver; // share the same driver
			addMarketplaceSkuHelper.wait = this.wait;
			addMarketplaceSkuHelper.util = this.util;

			// Get the newly added marketplace SKU
			String randomMarketplaceSku = addMarketplaceSkuHelper.addMarketplaceSKUInEditProduct();
			System.out.println("Random Marketplace SKU: " + randomMarketplaceSku);

			// If no SKU was returned → click cancel and fail the test
			if (randomMarketplaceSku == null) {
				System.out.println("No enabled integration found. Canceling Edit form...");
				Assert.fail("No enabled integration found. Test aborted after canceling the edit form.");
				return; // stop execution
			}


			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// 2. Scroll horizontally to make edit icon visible
			System.out.println("Scrolling right to reveal Edit icon to Located on Marketplace SKU Section");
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

			System.out.println("Clicking on Delete Icon against the Random Marketplace SKU added");

			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			System.out.println("Random Marketplace SKU: " + randomMarketplaceSku);

			WebElement skuElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.xpath("//p[contains(@class,'MuiTypography-root') and contains(normalize-space(.),'" + randomMarketplaceSku + "')]")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", skuElement);

			// Step 2: Locate the Delete button only in the same SKU block
			WebElement deleteButton = driver.findElement(By.xpath(
					"//p[contains(@class,'MuiTypography-root') and contains(normalize-space(.),'" + randomMarketplaceSku + "')]"
							+ "/ancestor::div[contains(@class,'MuiCardContent-root')]//button[contains(@id,'marketplace-sku-delete-btn')]"
					));

			// Step 3: Click the correct Delete button
			deleteButton.click();

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking on Save Button");
			WebElement saveProdutDetailsBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("update-form-save")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", saveProdutDetailsBtn);
			saveProdutDetailsBtn.click();

			// Verify Success Message
			wait = new WebDriverWait(driver, Duration.ofSeconds(20));

			WebElement successMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.xpath("//div[contains(@class,'MuiAlert-message') and normalize-space(text())='Product updated successfully']")
					));

			String actualMsg = successMsg.getText().trim();
			String expectedMsg = "Product updated successfully";

			Assert.assertEquals(actualMsg, expectedMsg, 
					"Success message mismatch! Expected: " + expectedMsg + " but Found: " + actualMsg);

		} catch (Exception e) {
			System.err.println("Error during delete marketplace sku: " + e.getMessage());
			Assert.fail("Exception in test: " + e.getMessage());
		}
	}
}
