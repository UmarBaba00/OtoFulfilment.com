package PurchaseOrder;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class EditPurchaseOrder extends BaseTest {

	WebDriverWait wait;
	JavascriptExecutor js;

	String mainWindowHandle;

	// Store updated values
	String updatedLocation;
	String updatedBatch;
	String updatedQuantity;

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToPurchaseOrdersTab();
		wait = new WebDriverWait(driver, Duration.ofSeconds(40));
		js = (JavascriptExecutor) driver;
	}

	@Test
	public void editPurchaseOrder() {

		try {

			// ================== ADD PURCHASE ORDER ==================
			AddPurchaseOrder poHelper = new AddPurchaseOrder();
			poHelper.driver = this.driver;
			poHelper.wait = this.wait;
			poHelper.util = this.util;

			String purchaseOrderNumber = poHelper.addPurchaseOrder();
			System.out.println("The Order Number is: " + purchaseOrderNumber);

			if (purchaseOrderNumber == null) {
				Assert.fail("No enabled order found. Test aborted.");
				return;
			}

			wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
					By.xpath("//div[@role='row' and @data-rowindex]")));

			List<WebElement> rows = driver.findElements(
					By.xpath("//div[@role='row' and @data-rowindex]"));

			boolean foundPending = false;
			String selectedRowIndex = null;

			for (WebElement row : rows) {

				String rowIndex = row.getAttribute("data-rowindex");

				String orderNumber = row.findElement(
						By.xpath(".//div[@data-field='poNumber']")).getText().trim();

				String status = row.findElement(
						By.xpath(".//div[@data-field='status']//span")).getText().trim();

				System.out.println("Row " + rowIndex +
						" => Order: " + orderNumber + " | Status: " + status);

				if (status.equalsIgnoreCase("pending")) {

					foundPending = true;
					selectedRowIndex = rowIndex;
					System.out.println("Found Pending Order: " + orderNumber);

					// Scroll right to reveal edit icon
					System.out.println("Clicking on Edit Icon");
					scrollTableToStart();
					WebElement editIcon = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("edit-po-" + rowIndex + "-button")));
					safeClick(editIcon);

					// ================== SWITCH TO POPUP ==================
					switchToNewWindow();

					System.out.println("Clicking on Edit Purchase Order Button");
					WebElement editPurchaseBtn = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("edit-po-from-details-button")));
					safeClick(editPurchaseBtn);

					// ================== UPDATE LOCATION ==================
					System.out.println("Select Location Dropdown");
					WebElement locationDP = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("locationId-select-rw")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", locationDP);
					locationDP.click();

					System.out.println("Selecting Country");
					WebElement selectLocation = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("option-10")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", selectLocation);
					Thread.sleep(500);
					selectLocation.click();
					updatedLocation = selectLocation.getText();

					// ================== UPDATE BATCH ==================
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
					updatedBatch = batch.getText();

					// ================== UPDATE QUANTITY ==================
					System.out.println("Entering Product Quantity");
					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					WebElement productQuantity = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.id("quantity-input-0")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", productQuantity);
					Actions actions = new Actions(driver);
					actions.doubleClick(productQuantity).perform();
					Thread.sleep(300);
					productQuantity.sendKeys(Keys.DELETE);
					updatedQuantity = "10";
					productQuantity.sendKeys(updatedQuantity);

					// ================== SAVE ==================
					WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("submit-edit-po-button")));
					safeClick(saveBtn);

					// ================== VERIFY SUCCESS MESSAGE ==================
					WebElement successMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.xpath("//div[contains(@class,'MuiAlert-message')]")));

					Assert.assertEquals(successMsg.getText().trim(),
							"Purchase Order updated successfully",
							"Success message mismatch!");

					System.out.println("Purchase Order updated successfully");

					// ================== SEARCH PURCHASE ORDER ==================
					System.out.println("Scrolling table to the left side");
					WebElement tableContainer2 = driver.findElement(By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]"));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = 0;", tableContainer2);

					// Wait for the table to update after order updated
					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					WebElement firstOrderCell = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.xpath("//div[@role='gridcell' and @data-field='poNumber'][1]")
							));
					selectedRowIndex = firstOrderCell.getText();
					System.out.println("Newly Edit Order Number: " + selectedRowIndex);

					// Verify Created Order in the Table
					Thread.sleep(2000);
					wait = new WebDriverWait(driver, Duration.ofSeconds(120));
					System.out.println("Search Edit Order");
					WebElement searchOrder = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.id("poNumber-filter-field")
							));
					searchOrder.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
					searchOrder.sendKeys(selectedRowIndex);
					searchOrder.sendKeys(Keys.ENTER);

					break;
				}
			}

			if (!foundPending) {
				Assert.fail("No pending order found in the table.");
			}

			// ================== CLICK SAME EDIT ICON AGAIN ==================
			System.out.println("Clicking same Edit Icon again for verification");
			scrollTableToStart();

			WebElement editIconAgain = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("edit-po-0-button")
					));
			safeClick(editIconAgain);

			switchToNewWindow();

			System.out.println("Clicking on Edit Purchase Order Button");
			WebElement editPurchaseBtnAgain = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("edit-po-from-details-button")));
			safeClick(editPurchaseBtnAgain);


			String actualLocation = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.id("locationId-select-rw")))
					.getText().trim();

			String actualBatch = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.id("items.0.batchId-select-rw")))
					.getText().trim();

			String actualQuantity = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.id("quantity-input-0")))
					.getAttribute("value");

			System.out.println("Expected Location: " + updatedLocation + " | Actual: " + actualLocation);
			System.out.println("Expected Batch: " + updatedBatch + " | Actual: " + actualBatch);
			System.out.println("Expected Quantity: " + updatedQuantity + " | Actual: " + actualQuantity);

			Assert.assertEquals(actualLocation, updatedLocation, "Location mismatch!");
			Assert.assertEquals(actualBatch, updatedBatch, "Batch mismatch!");
			Assert.assertEquals(actualQuantity, updatedQuantity, "Quantity mismatch!");

			System.out.println("All updated purchase order values verified successfully!");

		} catch (Exception e) {
			System.err.println("Error during edit purchase order: " + e.getMessage());
			Assert.fail("Test failed due to exception.");
		}
	}

	// =================== HELPER METHODS ===================

	private void safeClick(WebElement element) {
		js.executeScript("arguments[0].scrollIntoView({block:'center'});", element);
		js.executeScript("arguments[0].click();", element);
	}

	private void switchToNewWindow() {
		String mainWindow = driver.getWindowHandle();
		for (String h : driver.getWindowHandles()) {
			if (!h.equals(mainWindow)) {
				driver.switchTo().window(h);
				break;
			}
		}
	}

	private void scrollTableToStart() {
		WebElement tableContainer = driver.findElement(
				By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]"));
		js.executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth;", tableContainer);
		wait.until(webDriver ->
		js.executeScript("return document.readyState").equals("complete"));
	}
}
