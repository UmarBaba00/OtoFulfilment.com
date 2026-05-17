package Order;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class DeleteOrder extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.navigateToOrdersTab();
	}

	@Test(priority = 0)
	public void deleteOrder() throws Exception {

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// Find all rows in the order table
			List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
					By.xpath("//div[@role='row' and @data-rowindex]")
					));

			boolean foundPending = false;

			for (WebElement row : rows) {
				String rowIndex = row.getAttribute("data-rowindex");

				// Get Order Number
				WebElement orderNumber = row.findElement(By.xpath(".//div[@role='gridcell' and @data-field='orderNumber']"));
				String orderNumberText = orderNumber.getText().trim();

				// Get Status
				WebElement statusElement = row.findElement(By.xpath(".//div[@role='gridcell' and @data-field='status']//span"));
				String orderStatusText = statusElement.getText().trim();

				System.out.println("Row " + rowIndex + " => Order: " + orderNumberText + " | Status: " + orderStatusText);

				// If status is pending → perform delete
				if (orderStatusText.equalsIgnoreCase("pending")) {
					foundPending = true;
					System.out.println("Found Pending Order: " + orderNumberText);

					System.out.println("Preparing to delete order from row: " + rowIndex);

					// Re-locate table container (important after scrolling)
					WebElement tableContainer = wait.until(
							ExpectedConditions.presenceOfElementLocated(
									By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]")
									)
							);

					// Reset vertical scroll so header does not overlap
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollTop = 0;", tableContainer);
					Thread.sleep(300);

					// Scroll horizontally to reveal Delete icon
					((JavascriptExecutor) driver).executeScript(
							"arguments[0].scrollLeft = arguments[0].scrollWidth;", tableContainer);
					Thread.sleep(500);

					// Re-locate Delete button (DO NOT reuse old reference)
					WebElement deleteBtn = wait.until(
							ExpectedConditions.presenceOfElementLocated(
									By.id("delete-row-" + rowIndex + "-button")
									)
							);

					// Scroll to CENTER to avoid sticky header interception
					((JavascriptExecutor) driver).executeScript(
							"arguments[0].scrollIntoView({block:'center', inline:'center'});",
							deleteBtn
							);
					Thread.sleep(500);

					// Safe JS click (required for MUI)
					System.out.println("Clicking Delete icon using JS");
					((JavascriptExecutor) driver).executeScript("arguments[0].click();", deleteBtn);


					Thread.sleep(2000);

					// Switch to popup window
					String mainWindowHandle = driver.getWindowHandle();
					for (String handle : driver.getWindowHandles()) {
						if (!handle.equals(mainWindowHandle)) {
							driver.switchTo().window(handle);
							break;
						}
					}

					// Click Delete Button on Popup
					WebElement deleteBtnPopup = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("delete-integration-button-submit")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", deleteBtnPopup);
					Thread.sleep(500);
					deleteBtnPopup.click();

					// Verify success message
					WebElement successMsg = wait.until(ExpectedConditions.presenceOfElementLocated(
							By.xpath("//div[contains(text(),'Order Deleted Successfully')]")
							));
					String successText = successMsg.getText().trim();

					String expectedMsg = "Order Deleted Successfully";
					Assert.assertEquals(successText, expectedMsg, 
							"Success message mismatch! Expected: " + expectedMsg + " but Found: " + successText);

					// Print success message if assertion passes
					System.out.println("Order deleted successfully. Message displayed: " + successText);

					break; // stop loop after first pending order is deleted
				}
			}

			if (!foundPending) {
				String errorMsg = "No pending order found in the table.";
				System.err.println(errorMsg);
				Assert.fail(errorMsg); // Fail the test if no pending order
			}

		} catch (Exception e) {
			System.err.println("Error during order delete: " + e.getMessage());
			throw e; // rethrow exception so test fails properly
		}
	}


}
