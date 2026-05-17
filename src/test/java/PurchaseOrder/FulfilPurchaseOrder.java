package PurchaseOrder;

import java.time.Duration;
import java.util.List;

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

public class FulfilPurchaseOrder extends BaseTest {

	WebDriverWait wait;
	JavascriptExecutor js;
	String mainWindowHandle;

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToPurchaseOrdersTab();
		wait = new WebDriverWait(driver, Duration.ofSeconds(40));
		js = (JavascriptExecutor) driver;
		mainWindowHandle = driver.getWindowHandle();
	}

	@Test
	public void fulfilPurchaseOrder() {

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

			// ================== FIND PENDING ORDER ==================
			wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
					By.xpath("//div[@role='row' and @data-rowindex]")));

			List<WebElement> rows = driver.findElements(
					By.xpath("//div[@role='row' and @data-rowindex]"));

			boolean foundPending = false;
			String selectedRowIndex = null;

			for (WebElement row : rows) {
				String rowIndex = row.getAttribute("data-rowindex");
				String orderNumber = row.findElement(By.xpath(".//div[@data-field='poNumber']")).getText().trim();
				String status = row.findElement(By.xpath(".//div[@data-field='status']//span")).getText().trim();

				System.out.println("Row " + rowIndex + " => Order: " + orderNumber + " | Status: " + status);

				if (status.equalsIgnoreCase("pending")) {
					foundPending = true;
					selectedRowIndex = rowIndex;
					System.out.println("Found Pending Order: " + orderNumber);

					// ================== CLICK EDIT ICON ==================
					scrollTableToStart();
					WebElement editIcon = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("edit-po-" + rowIndex + "-button")));
					safeClick(editIcon);

					// ================== SWITCH TO POPUP ==================
					switchToNewWindow();

					// ================== FULFIL PURCHASE ORDER ==================
					WebElement fulfilItemsBtn = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("fulfil-po-button")));
					safeClick(fulfilItemsBtn);

					WebElement fulfilItemsFinalBtn = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("submit-fulfil-po-button")));
					safeClick(fulfilItemsFinalBtn);

					// ================== VERIFY SUCCESS MESSAGE ==================
					WebElement successMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.xpath("//div[contains(@class,'MuiAlert-message')]")));

					Assert.assertEquals(successMsg.getText().trim(),
							"Purchase Order fulfilled successfully",
							"Success message mismatch!");

					System.out.println("Purchase Order fulfilled successfully");

					// ================== CLOSE FORM ==================
					WebElement closeFormBtn = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("custom-modal-close")));
					safeClick(closeFormBtn);

					break;
				}
			}

			if (!foundPending) {
				Assert.fail("No pending order found in the table.");
			}

			// ================== VERIFY ORDER STATUS IN MAIN TABLE ==================
			driver.switchTo().window(mainWindowHandle);
			Thread.sleep(2000);

			System.out.println("Verifying that the Order status is 'fulfilled' in main table...");

			// Refresh table scroll
			System.out.println("Scrolling table to the left side");
			WebElement tableContainer2 = driver.findElement(By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]"));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = 0;", tableContainer2);

			// Locate row by order number
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			WebElement orderCell = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.xpath("//div[@role='row' and @data-rowindex]//div[@data-field='poNumber' and text()='" + purchaseOrderNumber + "']")));

			WebElement statusCell = orderCell.findElement(By.xpath("../div[@data-field='status']//span"));

			String finalStatus = statusCell.getText().trim();
			System.out.println("Order Number: " + purchaseOrderNumber + " | Status: " + finalStatus);

			Assert.assertEquals(finalStatus, "fulfilled", "Order status did not update to fulfilled!");
			System.out.println("Order status successfully updated to 'fulfilled'!");

		} catch (Exception e) {
			System.err.println("Error during fulfil purchase order: " + e.getMessage());
			Assert.fail("Test failed due to exception.");
		}
	}

	// =================== HELPER METHODS ===================

	private void safeClick(WebElement element) {
		js.executeScript("arguments[0].scrollIntoView({block:'center'});", element);
		js.executeScript("arguments[0].click();", element);
	}

	private void switchToNewWindow() {
		for (String h : driver.getWindowHandles()) {
			if (!h.equals(mainWindowHandle)) {
				driver.switchTo().window(h);
				break;
			}
		}
	}

	private void scrollTableToStart() {
		WebElement tableContainer = driver.findElement(
				By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]"));
		js.executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth;", tableContainer);
		wait.until(webDriver -> js.executeScript("return document.readyState").equals("complete"));
	}
}
