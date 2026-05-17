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

public class AssignCourier extends BaseTest {

	String updatedCourier;

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.navigateToOrdersTab();
	}

	@Test
	public void assignCourier() throws Exception {

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// Prepare EditOrder helper sharing same driver/wait/util
			EditOrder editOrderHelper = new EditOrder();
			editOrderHelper.driver = this.driver;
			editOrderHelper.wait = this.wait;
			editOrderHelper.util = this.util;

			// Get the orderNumber from editOrder() (create -> edit -> verify)
			String orderNumber = editOrderHelper.editOrder();
			System.out.println("The Order Number is: " + orderNumber);

			if (orderNumber == null || orderNumber.isEmpty()) {
				System.err.println("No order number returned from editOrder(); aborting");
				Assert.fail("No enabled order found. Test aborted.");
				return;
			}

			// Small wait for UI stability
			Thread.sleep(4000);

			// Refresh Orders Table
			WebElement refreshDataGrid = wait.until(ExpectedConditions.elementToBeClickable(By.id("datagrid-button-refresh")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", refreshDataGrid);
			Thread.sleep(1000);
			refreshDataGrid.click();

			Thread.sleep(4000);

			// Find the row for the order and click its Edit icon.
			// We try to find the edit button for the row containing the orderNumber.
			String editButtonXpath = "//div[@role='row' and .//div[@data-field='orderNumber' and normalize-space(text())='" 
					+ orderNumber + "']]//button[contains(@id,'edit-row-') and contains(@id,'-button')]";

			WebElement editIconAgain = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(editButtonXpath)));
			//			WebElement editIconAgain = wait.until(ExpectedConditions.elementToBeClickable(By.id("edit-row-0-button")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", editIconAgain);
			Thread.sleep(1000);
			editIconAgain.click();

			// Switch to popup window
			String mainWindowHandle2 = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle2)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// Select Courier Integration Dropdown
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Select Courier Integration Dropdown");

			WebElement courierIntegrationDP = wait.until(
					ExpectedConditions.elementToBeClickable(By.id("courierId-select-rw")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", courierIntegrationDP);
			courierIntegrationDP.click();

			// Fetch all courier options
			wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("//li[contains(@id,'option-')]")));

			List<WebElement> courierOptions = driver.findElements(
					By.xpath("//li[contains(@id,'option-')]"));

			// Fail if no courier OR only option-0 exists
			if (courierOptions.size() < 2) {
				Assert.fail("❌ Test Failed: Less than 2 courier options found. option-1 is not available.");
			}

			// Select courier starting from option-1
			System.out.println("Selecting Courier starting from option-1");
			WebElement courier = courierOptions.get(1); // index 1 = option-1

			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", courier);
			updatedCourier = courier.getText().trim();
			courier.click();

			System.out.println("Selected courier (option-1): " + updatedCourier);

			// Click Update Order button
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking on Update Order Button");
			WebElement updateOrderBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("id-edit-order-submit")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", updateOrderBtn);
			updateOrderBtn.click();

			// Wait for success message after saving courier
			WebElement successMsg = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("//div[contains(@class,'MuiAlert-message')]")
					));
			String successText = successMsg.getText().trim();
			String expectedMsg = "Order updated successfully!";
			Assert.assertEquals(successText, expectedMsg, "Success message mismatch after assigning courier");

			System.out.println("Order updated successfully after courier selection. Message: " + successText);

			driver.switchTo().window(mainWindowHandle2);
			Thread.sleep(1000);

			driver.navigate().refresh();

			// Wait for table to be present again
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//div[@role='grid']")));

			// Search the order using search field to find exact row quickly
			WebElement searchOrderagain = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("search")));
			searchOrderagain.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			searchOrderagain.sendKeys(orderNumber);
			searchOrderagain.sendKeys(Keys.ENTER);

			// Wait for results to load
			Thread.sleep(2000);

			// Scroll right to reveal courier column (if courier column is to the right)
			WebElement tableContainer = driver.findElement(By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]"));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth", tableContainer);

			// Build xpath to find courier cell in the row that matches orderNumber
			// More specific XPath: find the row by orderNumber then the <p> that lives under the span with aria-label='Print Shipping Label'
			String courierCellXpath = "//div[@role='row' and .//div[@data-field='orderNumber' and normalize-space(text())='"
					+ orderNumber + "']]//span[@aria-label='Print Shipping Label']//p[normalize-space()]";

			WebElement courierCell = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(courierCellXpath)));
			String courierInTable = courierCell.getText().trim();

			System.out.println("Courier shown in Orders table for order " + orderNumber + " : '" + courierInTable + "'");
			Assert.assertEquals(courierInTable, updatedCourier, "Courier in table does not match selected courier!");

			System.out.println("AssignCourier test passed: courier in table matches selected courier.");

		} catch (Exception e) {
			System.err.println("Error during assignCourier: " + e.getMessage());
			e.printStackTrace();
			throw e; // rethrow so test fails and stacktrace is visible
		}
	}
}
