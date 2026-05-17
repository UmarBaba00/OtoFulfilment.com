package Order;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class ProcessReturned extends BaseTest {

	WebDriverWait wait;
	JavascriptExecutor js;

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.navigateToOrdersTab();
		wait = new WebDriverWait(driver, Duration.ofSeconds(40));
		js = (JavascriptExecutor) driver;
	}

	@Test
	public void processReturnedOrder() throws Exception {

		Thread.sleep(5000);

		// =================== STEP 1: CREATE NEW ORDER ===================
		AddOrder addOrderHelper = new AddOrder();
		addOrderHelper.driver = this.driver;
		addOrderHelper.wait = this.wait;
		addOrderHelper.util = this.util;

		String orderNumber = addOrderHelper.addOrder();
		System.out.println("✔ Created Order: " + orderNumber);

		if (orderNumber == null) {
			Assert.fail("No order created. Test aborted.");
			return;
		}

		Thread.sleep(6000);

		// =================== STEP 2: FIND CREATED ORDER ===================
		WebElement orderRow = wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath("//div[@role='row' and .//div[@data-field='orderNumber' and text()='" + orderNumber + "']]")
				));

		String status = orderRow.findElement(By.xpath(".//div[@data-field='status']//span")).getText().trim();
		Assert.assertEquals(status, "Pending", "Newly created order should be Pending");

		// =================== STEP 3: DISPATCH ORDER ===================
		WebElement dispatchBtn = orderRow.findElement(By.xpath(".//button[contains(@id,'dispatch-row')]"));
		safeClick(dispatchBtn);
		switchToNewWindow();

		wait.until(ExpectedConditions.elementToBeClickable(By.id("confirm-dispatch"))).click();
		driver.switchTo().window(driver.getWindowHandle());

		// Wait until status changes to Completed
		wait.until(ExpectedConditions.textToBePresentInElement(
				orderRow.findElement(By.xpath(".//div[@data-field='status']//span")),
				"Completed"
				));
		System.out.println("✔ Order dispatched successfully. Status: Completed");

		// =================== STEP 4: PROCESS RETURN ===================
		WebElement processReturnIcon = orderRow.findElement(By.xpath(".//button[contains(@id,'return-row')]"));
		safeClick(processReturnIcon);
		switchToNewWindow();

		List<WebElement> productRows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
				By.xpath("//tbody/tr[contains(@class,'MuiTableRow-root')]")
				));

		// =================== STEP 5 & 6: ENTER RETURNABLE QUANTITY ===================
		for (WebElement productRow : productRows) {
			List<WebElement> cells = productRow.findElements(By.tagName("td"));
			if (cells.size() < 5) continue;

			String returnableText = cells.get(3).getText().trim(); // 4th column
			if (returnableText.isEmpty() || !returnableText.matches("\\d+")) continue;

			int returnableQty = Integer.parseInt(returnableText);
			WebElement qtyInput = cells.get(4).findElement(By.tagName("input")); // 5th column
			qtyInput.clear();
			qtyInput.sendKeys(String.valueOf(returnableQty));

			System.out.println("✔ Return Qty entered: " + returnableQty);
		}

		wait.until(ExpectedConditions.elementToBeClickable(By.id("process-return-button"))).click();

		WebElement successMsg = wait.until(ExpectedConditions.presenceOfElementLocated(
				By.xpath("//div[contains(text(),'Return processed successfully')]")
				));

		Assert.assertEquals(successMsg.getText().trim(),
				"Return processed successfully",
				"Success message mismatch");

		System.out.println("✔ Return processed successfully");

		driver.switchTo().window(driver.getWindowHandle());
		scrollTableToStart();

		// =================== STEP 7: VERIFY STATUS RETURNED ===================
		wait.until(ExpectedConditions.textToBePresentInElement(
				orderRow.findElement(By.xpath(".//div[@data-field='status']//span")),
				"Returned"
				));
		System.out.println("✔ Order status updated to Returned for Order: " + orderNumber);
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
				By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]")
				);
		js.executeScript("arguments[0].scrollLeft = 0;", tableContainer);
		wait.until(webDriver -> js.executeScript("return document.readyState").equals("complete"));
	}
}
