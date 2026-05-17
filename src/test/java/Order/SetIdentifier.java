package Order;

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

public class SetIdentifier extends BaseTest {


	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.navigateToOrdersTab();
	}

	@Test
	public void editOrder() throws Exception {

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// Call the helper method directly
			AddOrder addOrderHelper = new AddOrder();
			addOrderHelper.driver = this.driver; // share the same driver
			addOrderHelper.wait = this.wait;
			addOrderHelper.util = this.util;

			// Get the newly added order
			String orderNumber = addOrderHelper.addOrder();
			System.out.println("The Order Number is: " + orderNumber); 

			// If no Order was returned → click cancel and fail the test
			if (orderNumber == null) {
				System.out.println("No order found. Canceling Edit form...");
				Assert.fail("No enabled order found. Test aborted after canceling the edit form.");
				return; // stop execution
			}


			Thread.sleep(6000);

			// Refresh Orders Table
			WebElement refreshDataGrid = wait.until(ExpectedConditions.elementToBeClickable(By.id("datagrid-button-refresh")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", refreshDataGrid);
			Thread.sleep(1000);
			refreshDataGrid.click();

			Thread.sleep(6000);

			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// Find all rows in the order table
			List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
					By.xpath("//div[@role='row' and @data-rowindex]")
					));

			boolean foundPending = false;

			for (WebElement row : rows) {
				String rowIndex = row.getAttribute("data-rowindex");

				// Get Order Number in this row
				WebElement orderNumber1 = row.findElement(By.xpath(".//div[@role='gridcell' and @data-field='orderNumber']"));
				String orderNumberText = orderNumber1.getText().trim();

				// Get Status in this row
				WebElement statusElement = row.findElement(By.xpath(".//div[@role='gridcell' and @data-field='status']//span"));
				String orderStatusText = statusElement.getText().trim();

				System.out.println("Row " + rowIndex + " => Order: " + orderNumberText + " | Status: " + orderStatusText);

				// If status is pending → perform editing
				if (orderStatusText.equalsIgnoreCase("pending")) {
					foundPending = true;
					System.out.println("Found Pending Order: " + orderNumberText);

					// ================= FIX: Reset scroll & safely click Identifier =================
					System.out.println("Resetting vertical scroll to top");
					WebElement tableContainer = driver.findElement(
							By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]")
							);
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollTop = 0;", tableContainer);
					Thread.sleep(500);

					System.out.println("Scrolling right to reveal Identifier icon");
					((JavascriptExecutor) driver).executeScript(
							"arguments[0].scrollLeft = arguments[0].scrollWidth;", tableContainer);
					Thread.sleep(500);

					System.out.println("Locating Identifier Icon");
					WebElement identifierIcon = wait.until(ExpectedConditions.presenceOfElementLocated(
							By.id("identifiers-row-" + rowIndex + "-button")
							));

					// Scroll to CENTER of viewport (avoids header overlap)
					((JavascriptExecutor) driver).executeScript(
							"arguments[0].scrollIntoView({block:'center', inline:'center'});",
							identifierIcon
							);
					Thread.sleep(500);

					// Safe JS click (MUI recommended)
					System.out.println("Clicking on Identifier Icon using JS");
					((JavascriptExecutor) driver).executeScript("arguments[0].click();", identifierIcon);

					// === Now continue with your existing popup handling ===
					Thread.sleep(2000);

					// Switch to popup window
					String mainWindowHandle = driver.getWindowHandle();
					for (String handle : driver.getWindowHandles()) {
						if (!handle.equals(mainWindowHandle)) {
							driver.switchTo().window(handle);
							break;
						}
					}

					// Wait for modal to appear
					WebElement identifierModal = wait.until(
							ExpectedConditions.visibilityOfElementLocated(
									By.id("modal-body"))
							);

					// Wait for checkboxes to be present
					List<WebElement> checkboxes = wait.until(
							ExpectedConditions.presenceOfAllElementsLocatedBy(
									By.xpath("//div[@id='modal-body']//input[@type='checkbox']")
									)
							);

					System.out.println("Total identifiers found: " + checkboxes.size());

					// Select first two identifiers
					if (checkboxes.size() >= 2) {

						((JavascriptExecutor) driver)
						.executeScript("arguments[0].click();", checkboxes.get(0));
						Thread.sleep(500);

						((JavascriptExecutor) driver)
						.executeScript("arguments[0].click();", checkboxes.get(1));
						Thread.sleep(500);

						System.out.println("First two identifiers selected successfully.");
					} else {
						Assert.fail("Less than 2 identifiers available in popup.");
					}

					wait = new WebDriverWait(driver, Duration.ofSeconds(120));
					System.out.println("Clicking on Cancel Order Button");
					WebElement setIdentifierBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("set-identifiers-submit")));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", setIdentifierBtn);
					setIdentifierBtn.click();

					// Verify success message
					WebElement successMsg = wait.until(ExpectedConditions.presenceOfElementLocated(
							By.xpath("//div[contains(@class,'MuiAlert-message')]")
							));
					String successText = successMsg.getText().trim();

					String expectedMsg = "Order identifiers updated";
					Assert.assertEquals(successText, expectedMsg, 
							"Success message mismatch! Expected: " + expectedMsg + " but Found: " + successText);

					System.out.println("Identifier updated successfully. Message displayed: " + successText);

					// Switch back to the main window
					driver.switchTo().window(mainWindowHandle);
					Thread.sleep(6000);

					System.out.println("Scrolling table to the left side");
					WebElement tableContainer2 = driver.findElement(By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]"));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = 0;", tableContainer2);

					// Verify Created Order in the Table
					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Search Edit Order");
					WebElement searchOrder = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.name("search")
							));
					searchOrder.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
					searchOrder.sendKeys(orderNumber);
					searchOrder.sendKeys(Keys.ENTER);


					break; // Stop loop after first pending order

				}
			}

			if (!foundPending) {
				String errorMsg = "No pending order found in the table.";
				System.err.println(errorMsg);
				Assert.fail(errorMsg); // Fail the test if no pending order
			}


		} catch (Exception e) {
			System.err.println("Error during set order identifiers: " + e.getMessage());
		}
	}
}
