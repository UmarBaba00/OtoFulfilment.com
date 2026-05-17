package Order;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.*;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class SplitOrderHistory extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.navigateToOrdersTab();
	}

	@Test(priority = 1)
	public void splitOrderHistoryTest() throws Exception {

		String orderNumber = null;
		String targetRowIndex = null;

		try {

			// 1️ PRE-REQUEST → Split Order
			SplitOrder split = new SplitOrder();
			split.driver = this.driver;
			split.wait = this.wait;
			split.util = this.util;

			orderNumber = split.splitOrder(); // ex: ORD-271
			Assert.assertNotNull(orderNumber, "Split Order Number not returned!");

			System.out.println("Split Order For History Test: " + orderNumber);
			Thread.sleep(3000);

			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// 2️ Find the same row for orderNumber (already visible)
			List<WebElement> rows = driver.findElements(
					By.xpath("//div[@role='row' and @data-rowindex]")
					);

			WebElement targetRow = null;

			for (WebElement row : rows) {

				WebElement orderCell = row.findElement(
						By.xpath(".//div[@data-field='orderNumber']")
						);

				String rowOrderNumber = orderCell.getText().trim();

				if (rowOrderNumber.equals(orderNumber)) {
					targetRow = row;
					targetRowIndex = row.getAttribute("data-rowindex");
					break;
				}
			}

			if (targetRow == null) {
				Assert.fail("Could not find highlighted split order row!");
			}

			System.out.println("Located split order row: " + orderNumber);

			System.out.println("Preparing to click History icon for split order");

			// Locate virtual scroller fresh
			WebElement tableScroll = wait.until(
					ExpectedConditions.presenceOfElementLocated(
							By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]")
							)
					);

			// Reset vertical scroll (prevents row jumping)
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollTop = 0;", tableScroll);
			Thread.sleep(300);

			// Scroll horizontally to reveal History column
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollLeft = arguments[0].scrollWidth;", tableScroll
					);
			Thread.sleep(600);

			// Calculate row offset instead of scrollIntoView
			int rowOffset = Integer.parseInt(targetRowIndex) * 52; // 52px per MUI row
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollTop = arguments[1];",
					tableScroll,
					rowOffset
					);
			Thread.sleep(600);

			// Re-locate History icon (NEVER reuse old ref)
			WebElement historyIcon = wait.until(
					ExpectedConditions.presenceOfElementLocated(
							By.id("history-row-" + targetRowIndex + "-button")
							)
					);

			// Scroll icon to CENTER
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollIntoView({block:'center', inline:'center'});",
					historyIcon
					);
			Thread.sleep(400);

			// Safe JS click (required for MUI)
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", historyIcon);

			System.out.println("History Icon clicked for: " + orderNumber);

			// 5️ Get History Popup
			WebElement popup = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.xpath("//div[contains(@class,'MuiPaper-root')]"))
					);

			Assert.assertTrue(popup.isDisplayed(), "History popup not visible!");

			System.out.println("History popup displayed!");

			// 6 Read split details from History Popup using visible text
			WebElement splitNoteElem = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.xpath("//div[@data-field='note']//span[starts-with(text(),'Order split into')]")
							));

			String noteText = splitNoteElem.getText().trim();
			System.out.println("Note Text: " + noteText);


			// Example titleText:
			// "Order split into 2 new order(s): ORD-284, ORD-285"

			// 6.1 Extract child order numbers from title
			Pattern p = Pattern.compile("ORD-\\d+");
			Matcher m = p.matcher(noteText);

			List<String> childOrders = new ArrayList<>();
			while (m.find()) {
				childOrders.add(m.group());
			}

			System.out.println("Extracted Child Orders: " + childOrders);

			Assert.assertTrue(childOrders.size() > 0,
					"No child orders extracted from note title attribute!");

			// 6.2 Close the popup
			WebElement closeButton = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.id("custom-modal-close")
							)
					);
			Thread.sleep(6000);
			closeButton.click();
			Thread.sleep(1000);

			System.out.println("Popup closed.");


			// 6.3 Validate child orders in the order table
			for (String child : childOrders) {

				boolean found = false;

				List<WebElement> rows1 = driver.findElements(
						By.xpath("//div[@role='row' and @data-rowindex]")
						);

				for (WebElement row : rows1) {

					WebElement orderCell = row.findElement(
							By.xpath(".//div[@data-field='orderNumber']")
							);

					if (!orderCell.getText().trim().equals(child)) {
						continue;
					}

					// Found the order → Now check status
					WebElement statusCell = row.findElement(
							By.xpath(".//div[@data-field='status']//span")
							);

					String status = statusCell.getText().trim().toLowerCase();

					System.out.println("Found Order: " + child + " | Status: " + status);

					// Verify status is pending
					Assert.assertEquals(status, "pending",
							"Order " + child + " status is NOT pending!");

					// Highlight for debugging
					((JavascriptExecutor) driver).executeScript(
							"arguments[0].style.border='3px solid lime';", orderCell
							);

					found = true;
					break;
				}

				if (!found) {
					Assert.fail("Child order was NOT found in table: " + child);
				}
			}

			System.out.println("All Child Orders Found & Verified Successfully!");


			// 7 Validate parent order for each child order via history popup
			for (String child : childOrders) {

				System.out.println("\n Searching Child Order: " + child);
				boolean foundChild = false;

				// Re-locate rows FRESH for each child (prevents stale element)
				List<WebElement> rows2 = wait.until(
						ExpectedConditions.presenceOfAllElementsLocatedBy(
								By.xpath("//div[@role='row' and @data-rowindex]")
								)
						);

				for (WebElement row : rows2) {

					// Re-find the order cell inside the row (prevents stale)
					WebElement orderCell = row.findElement(
							By.xpath(".//div[@data-field='orderNumber']")
							);

					if (!orderCell.getText().trim().equals(child)) continue;

					foundChild = true;
					String rowIndex = row.getAttribute("data-rowindex");

					// Scroll to the row
					((JavascriptExecutor) driver).executeScript(
							"arguments[0].scrollIntoView(true);", orderCell
							);
					Thread.sleep(500);

					// Click history icon
					String childHistoryButtonXPath = "//button[@id='history-row-" + rowIndex + "-button']";
					WebElement childHistoryIcon = wait.until(
							ExpectedConditions.elementToBeClickable(
									By.xpath(childHistoryButtonXPath)
									)
							);
					((JavascriptExecutor) driver).executeScript("arguments[0].click();", childHistoryIcon);

					System.out.println("History icon clicked for " + child);

					// Get History Popup
					WebElement popupChild = wait.until(
							ExpectedConditions.visibilityOfElementLocated(
									By.xpath("//div[contains(@class,'MuiPaper-root')]")
									)
							);

					System.out.println("History popup displayed!");


					// Re-locate the history note inside popup
					WebElement noteElemChild = wait.until(
							ExpectedConditions.visibilityOfElementLocated(
									By.xpath("//div[contains(@class,'MuiDataGrid-row')]//span[starts-with(@id,'note-cell-')]")
									)
							);

					String historyText = noteElemChild.getText().trim();
					System.out.println("History Note Text: " + historyText);


					// Extract parent order number
					Matcher m2 = Pattern.compile("ORD-\\d+").matcher(historyText);
					String parentOrderFound = null;

					while (m2.find()) {
						String ord = m2.group();
						if (!ord.equals(child)) {
							parentOrderFound = ord;
							break;
						}
					}

					Assert.assertNotNull(parentOrderFound,
							"Parent order not found in history note for " + child);
					Assert.assertEquals(parentOrderFound, orderNumber,
							"Parent order mismatch for " + child);

					System.out.println("Parent Order Verified: " + parentOrderFound);


					// Close the popup (re-find close button)
					WebElement closeBtnChild = wait.until(
							ExpectedConditions.elementToBeClickable(
									By.xpath("//button[@id='custom-modal-close']")
									)
							);

					((JavascriptExecutor) driver).executeScript("arguments[0].click();", closeBtnChild);
					Thread.sleep(800);

					System.out.println("Popup closed for " + child);

					break;  // stop row loop for this child
				}

				if (!foundChild) {
					Assert.fail("Child order not found in table: " + child);
				}
				// Refresh the page before next iteration
				driver.navigate().refresh();
				Thread.sleep(3000); // wait for table to reload
			}


		} catch (Exception e) {
			System.err.println("Error in Order History Test: " + e.getMessage());
			e.printStackTrace();
			Assert.fail("Order History Test Failed: " + e.getMessage());
		}
	}
}
