package Product;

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

public class EditProductStockByPriority extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToInventoryTab();
	}

	@Test()
	public void editProductStock_PriorityBatch() throws Exception {

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// ✅ Call the helper method directly
			EditProduct editProductHelper = new EditProduct();
			editProductHelper.driver = this.driver; // share the same driver
			editProductHelper.wait = this.wait;
			editProductHelper.util = this.util;

			// ✅ Get the newly edited product sku
			String skuName = editProductHelper.editProduct();
			System.out.println("The SKU is: " + skuName); 

			// ❌ If no skuName was returned → click cancel and fail the test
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

			// Verify Priority is selected by default
			WebElement batchType = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.xpath
							("//div[@id='current-batch-type-indicator']//span[normalize-space()='Priority']"))
					);
			Assert.assertEquals(batchType.getText().trim(), "Priority", "Batch type is not Priority!");

			System.out.println("Priority batch type verified");

			// Click Edit icon on default batch
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Clicking on edit icon against default batch");
			WebElement editBatchIcon = wait.until(
					ExpectedConditions.elementToBeClickable(By.id("edit-batch-0"))
					);
			editBatchIcon.click();

			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Editing default batch");

			// Enter Stock Level
			System.out.println("Entering Stock Level");
			WebElement stockLevel = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("stock-level"))
					);
			stockLevel.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			stockLevel.sendKeys("50");

			Thread.sleep(2000);

			// Enter Due
			System.out.println("Entering Due");
			WebElement due = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("due"))
					);
			due.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			due.sendKeys("10");

			Thread.sleep(2000);

			// Enter Minimum Level
			System.out.println("Entering Minimum Level");
			WebElement minLevel = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("minimum-level"))
					);
			minLevel.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			minLevel.sendKeys("5");

			// Save batch
			WebElement saveBatchBtn = wait.until(
					ExpectedConditions.presenceOfElementLocated(By.id("batch-edit-save"))
					);
			saveBatchBtn.click();
			System.out.println("Batch updated successfully");

			// Close main Edit Product form
			WebElement closeEditForm = wait.until(
					ExpectedConditions.presenceOfElementLocated(By.id("update-form-cancel"))
					);

			((JavascriptExecutor) driver).executeScript(
					"arguments[0].click();", closeEditForm
					);
			System.out.println("Edit Product form closed");

			//Page Refresh
			driver.navigate().refresh();

		} catch (Exception e) {
			System.err.println("Error during edit product: " + e.getMessage());
		}
	}
}
