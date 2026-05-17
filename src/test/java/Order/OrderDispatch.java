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

public class OrderDispatch extends BaseTest{

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.navigateToOrdersTab();
	}

	@Test(priority = 0)
	public void orderDispatch() throws Exception {

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// Find all rows in the order table
			List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
					By.xpath("//div[@role='row' and @data-rowindex]")
					));

			boolean foundPending = false;

			for (WebElement row : rows) {
				String rowIndex = row.getAttribute("data-rowindex");

				// Get Order Number in this row
				WebElement orderNumber = row.findElement(By.xpath(".//div[@role='gridcell' and @data-field='orderNumber']"));
				String orderNumberText = orderNumber.getText().trim();

				// Get Status in this row
				WebElement statusElement = row.findElement(By.xpath(".//div[@role='gridcell' and @data-field='status']//span"));
				String orderStatusText = statusElement.getText().trim();

				System.out.println("Row " + rowIndex + " => Order: " + orderNumberText + " | Status: " + orderStatusText);

				// If status is pending → perform dispatch
				if (orderStatusText.equalsIgnoreCase("pending")) {
					foundPending = true;
					System.out.println("Found Pending Order: " + orderNumberText);

					// ================= FIX: Reset scroll & safely click Edit =================
					System.out.println("Resetting vertical scroll to top");
					WebElement tableContainer = driver.findElement(
							By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]")
					);
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollTop = 0;", tableContainer);
					Thread.sleep(500);

					System.out.println("Scrolling right to reveal Edit icon");
					((JavascriptExecutor) driver).executeScript(
							"arguments[0].scrollLeft = arguments[0].scrollWidth;", tableContainer);
					Thread.sleep(500);

					// Click Dispatch button for this row
					System.out.println("Locating Dispatch");
					WebElement dispatchBtn = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("dispatch-row-" + rowIndex + "-button")
							));

					((JavascriptExecutor) driver).executeScript(
							"arguments[0].scrollIntoView({block:'center', inline:'center'});",
							dispatchBtn
					);
					Thread.sleep(500);
					System.out.println("Clicking on Edit Icon using JS");
					((JavascriptExecutor) driver).executeScript("arguments[0].click();", dispatchBtn);

					Thread.sleep(2000);

					// Switch to popup window
					String mainWindowHandle = driver.getWindowHandle();
					for (String handle : driver.getWindowHandles()) {
						if (!handle.equals(mainWindowHandle)) {
							driver.switchTo().window(handle);
							break;
						}
					}

					// Verify Order Number in popup
					WebElement popupHeader = wait.until(ExpectedConditions.presenceOfElementLocated(
							By.xpath("//p[contains(@class, 'MuiTypography-root MuiTypography-body1 mb-4')]")
							));
					String popupText = popupHeader.getText().trim();

					if (popupText.contains(orderNumberText)) {
						System.out.println("Popup text contains the order number.");
					} else {
						System.out.println("Popup text does not contain the order number! Found: " + popupText);
					}

					// Click Dispatch Button on Popup Window
					WebElement dispatchBtnPopup = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("confirm-dispatch")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", dispatchBtnPopup);
					Thread.sleep(500);
					dispatchBtnPopup.click();

					// Verify success message
					WebElement successMsg = wait.until(ExpectedConditions.presenceOfElementLocated(
							By.xpath("//div[contains(@class,'MuiAlert-message')]")
							));
					String successText = successMsg.getText().trim();

					String expectedMsg = "Order " + orderNumberText + " dispatched successfully!";
					Assert.assertEquals(successText, expectedMsg, 
							"Success message mismatch! Expected: " + expectedMsg + " but Found: " + successText);

					// Print success message if assertion passes
					System.out.println("Order deleted successfully. Message displayed: " + successText);

					break; // Stop loop after first pending order
				}
			}

			if (!foundPending) {
				String errorMsg = "No pending order found in the table.";
				System.err.println(errorMsg);
				Assert.fail(errorMsg); // Fail the test if no pending order
			}

		} catch (Exception e) {
			System.err.println("Error during order dispatch: " + e.getMessage());
			throw e; // rethrow exception so test fails properly
		}
	}

}
