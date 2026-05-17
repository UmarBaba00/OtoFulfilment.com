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

public class SplitOrder extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.navigateToOrdersTab();
	}

	public String splitOrder() {

		String splitOrderNumber = null;

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// Create new order
			AddOrder addOrderHelper = new AddOrder();
			addOrderHelper.driver = this.driver;
			addOrderHelper.wait = this.wait;
			addOrderHelper.util = this.util;

			String orderNumber = addOrderHelper.addOrder();
			System.out.println("Newly Created Order Number: " + orderNumber);

			if (orderNumber == null) {
				Assert.fail("Order not created!");
				return null;
			}

			Thread.sleep(6000);

			// Get all rows from order table
			List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
					By.xpath("//div[@role='row' and @data-rowindex]")));

			boolean foundPending = false;

			for (WebElement row : rows) {

				String rowIndex = row.getAttribute("data-rowindex");

				WebElement orderCell = row.findElement(By.xpath(".//div[@data-field='orderNumber']"));
				String rowOrderNumber = orderCell.getText().trim();

				WebElement statusCell = row.findElement(By.xpath(".//div[@data-field='status']//span"));
				String status = statusCell.getText().trim();

				// Only split the SAME order we created (pending status)
				if (status.equalsIgnoreCase("pending") && rowOrderNumber.equals(orderNumber)) {

					foundPending = true;

					// Scroll Right → reveal Split icon
					WebElement table = driver.findElement(By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]"));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth;", table);

					WebElement splitIcon = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("split-row-" + rowIndex + "-button")));

					splitIcon.click();
					Thread.sleep(2000);

					// Switch to split popup
					String mainWindow = driver.getWindowHandle();
					for (String h : driver.getWindowHandles()) {
						if (!h.equals(mainWindow)) {
							driver.switchTo().window(h);
							break;
						}
					}

					// Get available qty
					List<WebElement> qtyCells = driver.findElements(
							By.xpath("//td[contains(@class,'MuiTableCell-alignCenter')]"));

					for (WebElement cell : qtyCells) {
						String cellText = cell.getText().trim();

						if (cellText.matches("\\d+")) {

							int qty = Integer.parseInt(cellText);
							int splitQty = qty / 2;

							WebElement splitInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
									By.id("split-input-0")));

							splitInput.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
							splitInput.sendKeys(String.valueOf(splitQty));

							// Preview split
							WebElement preview = wait.until(ExpectedConditions.elementToBeClickable(
									By.id("split-preview-btn")));
							preview.click();

							// Confirm split
							WebElement confirm = wait.until(ExpectedConditions.elementToBeClickable(
									By.id("split-confirm-btn")));
							confirm.click();

							// Validate success
							WebElement successMsg = wait.until(ExpectedConditions.presenceOfElementLocated(
									By.xpath("//div[contains(@class,'MuiAlert-message')]")));

							Assert.assertEquals(
									successMsg.getText().trim(),
									"This action will create 1 new order(s) and update the original order."
									);

							// Switch back
							driver.switchTo().window(mainWindow);
							Thread.sleep(6000);

							// ================================
							// 🔄 FIND SAME ORDER & CHECK STATUS
							// ================================

							// Scroll left to show order number column
							((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = 0;", table);
							Thread.sleep(1500);

							List<WebElement> updatedRows = driver.findElements(
									By.xpath("//div[@role='row' and @data-rowindex]")
									);

							boolean foundOrder = false;

							for (WebElement updatedRow : updatedRows) {

								WebElement updatedOrderCell = updatedRow.findElement(
										By.xpath(".//div[@data-field='orderNumber']")
										);
								String currentOrder = updatedOrderCell.getText().trim();

								if (!currentOrder.equals(orderNumber))
									continue;

								WebElement updatedStatusCell = updatedRow.findElement(
										By.xpath(".//div[@data-field='status']//span")
										);
								String updatedStatus = updatedStatusCell.getText().trim();

								Assert.assertEquals(updatedStatus, "Split", "❌ Order status did NOT change to Split!");

								System.out.println("Order Found: " + currentOrder + " | Status: " + updatedStatus);

								// Highlight this order row
								((JavascriptExecutor) driver).executeScript(
										"arguments[0].scrollIntoView(true);", updatedOrderCell);
								Thread.sleep(500);

								((JavascriptExecutor) driver).executeScript(
										"arguments[0].style.border='3px solid yellow'", updatedOrderCell);

								System.out.println("Highlighted Order: " + currentOrder);

								splitOrderNumber = currentOrder;
								foundOrder = true;

								break;
							}

							if (!foundOrder) {
								Assert.fail("Could not find order " + orderNumber + " after splitting!");
							}

							return splitOrderNumber;
						}
					}
				}
			}

			if (!foundPending) {
				Assert.fail("No pending order found.");
			}

		} catch (Exception e) {
			System.err.println("Error during split order: " + e.getMessage());
		}

		return splitOrderNumber;
	}

	@Test(priority = 0)
	public void splitOrder1() throws Exception {
		splitOrder();
	}
}
