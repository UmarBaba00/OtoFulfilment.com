package Order;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.*;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class MergeOrderHistory extends BaseTest {

	WebDriverWait wait;

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.navigateToOrdersTab();
		wait = new WebDriverWait(driver, Duration.ofSeconds(40));
	}

	@Test
	public void mergedOrderHistoryTest() {
		try {
			// 1️ PRE-STEP → MERGE TWO ORDERS
			MergeOrder merge = new MergeOrder();
			merge.driver = driver;
			merge.wait = wait;
			merge.util = util;

			String[] mergedOrders = merge.mergeOrdersAndReturnNumbers();
			String order1 = mergedOrders[0];
			String order2 = mergedOrders[1];

			System.out.println("Merged Orders Received: " + order1 + ", " + order2);

			Thread.sleep(5000);

			// 2️ FIND BOTH MERGED ORDERS IN TABLE
			List<String> parentOrders = new ArrayList<>();

			for (String mergedOrder : mergedOrders) {

				System.out.println("\n Searching merged order in table: " + mergedOrder);

				boolean found = false;
				List<WebElement> rows = driver.findElements(
						By.xpath("//div[@role='row' and @data-rowindex]")
						);

				for (WebElement row : rows) {

					String rowOrder = row.findElement(
							By.xpath(".//div[@data-field='orderNumber']")
							).getText().trim();

					if (!rowOrder.equals(mergedOrder))
						continue;

					found = true;

					String status = row.findElement(
							By.xpath(".//div[@data-field='status']//span")
							).getText().trim();

					Assert.assertEquals(
							status.toLowerCase(),
							"merged",
							"Order is not merged!"
							);

					System.out.println("Found merged order: " + mergedOrder);

					// Scroll to row
					((JavascriptExecutor) driver).executeScript(
							"arguments[0].scrollIntoView(true);", row
							);
					Thread.sleep(500);

					// 3 CLICK HISTORY ICON FOR MERGED ORDER
					String rowIndex = row.getAttribute("data-rowindex");
					String historyButtonXPath = "//button[@id='history-row-" + rowIndex + "-button']";

					WebElement historyIcon = wait.until(
							ExpectedConditions.elementToBeClickable(By.xpath(historyButtonXPath))
							);
					historyIcon.click();

					System.out.println("History icon clicked for merged order " + mergedOrder);

					// 4️ READ PARENT ORDER FROM HISTORY POPUP
					WebElement popup = wait.until(
							ExpectedConditions.visibilityOfElementLocated(
									By.xpath("//div[contains(@class,'MuiPaper-root')]")
									)
							);

					// Correct XPath based on your screenshot
					WebElement noteElem = wait.until(
							ExpectedConditions.visibilityOfElementLocated(
									By.xpath("//span[starts-with(@id,'note-cell-') and starts-with(text(),'Order merged into')]")
									));

					String noteText = noteElem.getText().trim();
					System.out.println("Merge Note Text: " + noteText);

					Matcher m = Pattern.compile("ORD-\\d+").matcher(noteText);
					String parentOrder = null;

					if (m.find()) {
						parentOrder = m.group();
					}

					Assert.assertNotNull(parentOrder, "Parent order not detected for " + mergedOrder);
					System.out.println("Parent Order Found: " + parentOrder);

					parentOrders.add(parentOrder);

					// Close popup
					WebElement closeBtn = popup.findElement(By.xpath("//button[@id='custom-modal-close']"));
					closeBtn.click();
					Thread.sleep(1000);

					break;
				}

				if (!found) {
					Assert.fail("Merged order not found in table: " + mergedOrder);
				}
			}

			// 5️ NOW VALIDATE PARENT ORDER HISTORY

			String parentOrderFinal = parentOrders.get(0); // Both children return same parent

			System.out.println("Validating Parent Order: " + parentOrderFinal);

			// Find parent order
			WebElement parentRow = null;
			List<WebElement> rows = driver.findElements(
					By.xpath("//div[@role='row' and @data-rowindex]")
					);

			for (WebElement row : rows) {
				String rowOrder = row.findElement(
						By.xpath(".//div[@data-field='orderNumber']")
						).getText().trim();

				if (rowOrder.equals(parentOrderFinal)) {
					parentRow = row;
					break;
				}
			}

			Assert.assertNotNull(parentRow, "Parent order not found in table!");

			String parentIdx = parentRow.getAttribute("data-rowindex");

			// Always re-locate table after update
			WebElement tableContainer = wait.until(
					ExpectedConditions.presenceOfElementLocated(
							By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]")
							)
					);

			// Reset scroll (important after re-render)
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollTop = 0;", tableContainer);
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollLeft = arguments[0].scrollWidth;", tableContainer);
			Thread.sleep(500);

			// Click parent history
			String parentHistoryXPath = "//button[@id='history-row-" + parentIdx + "-button']";

			WebElement parentHistoryBtn = wait.until(
					ExpectedConditions.elementToBeClickable(By.xpath(parentHistoryXPath))
					);
			parentHistoryBtn.click();

			System.out.println("Parent history icon clicked.");

			// 6️ READ CHILD ORDERS IN PARENT HISTORY POPUP
			WebElement popup = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.xpath("//div[contains(@class,'MuiPaper-root')]")
							)
					);

			WebElement noteElemParent = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.xpath("//div[contains(@class,'MuiDataGrid-row')]//span[starts-with(@id,'note-cell-')]")
							));

			String noteParentText = noteElemParent.getText().trim();
			System.out.println("Parent Merge History Note: " + noteParentText);

			// Extract child orders
			Matcher childMatcher = Pattern.compile("ORD-\\d+").matcher(noteParentText);

			List<String> extractedChildren = new ArrayList<>();
			while (childMatcher.find()) {
				extractedChildren.add(childMatcher.group());
			}

			System.out.println("Extracted Child Orders from parent history: " + extractedChildren);

			// 7️ VERIFY CHILD ORDERS MATCH ORIGINAL TWO
			Assert.assertTrue(
					extractedChildren.contains(order1) && extractedChildren.contains(order2),
					"Child orders mismatch!"
					);

			System.out.println("SUCCESS → Both child orders verified correctly!");

			// Close popup
			popup.findElement(By.xpath("//button[@id='custom-modal-close']")).click();

		} catch (Exception e) {
			System.err.println("Error in Merge Order History Test: " + e.getMessage());
			e.printStackTrace();
			Assert.fail("Merge Order History Test Failed: " + e.getMessage());
		}
	}
}
