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

public class PickExecution extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		wait = new WebDriverWait(driver, Duration.ofSeconds(120));
	}

	@Test
	public void completePickOrder() {

		WebDriverWait wait;
		String pickNumbers = "";

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			Thread.sleep(5000);
			
			
			// ================== PickOrders Helper ==================
			PickOrders pickHelper = new PickOrders();
			pickHelper.driver = driver;
			pickHelper.wait = wait;
			pickHelper.util = util;

			// Create Pick → Get Pick Number
			String[] result = pickHelper.pickOrdersAndReturnNumbers();
			String pickNumber = result[2];
			
			Thread.sleep(2000);
			
			util.NavigateToPicksTab();
			Thread.sleep(5000);

			// ==============STEP 1: FIND PICK WITH STATUS = In Progress==============//
			List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
					By.xpath("//div[@role='row' and @data-rowindex]")
					));

			boolean pickFound = false;

			for (WebElement row : rows) {

				String rowIndex = row.getAttribute("data-rowindex");

				WebElement pickCell = row.findElement(By.xpath(".//div[@data-field='pickNumber']"));
				String currentPick = pickCell.getText().trim();

				WebElement statusCell = row.findElement(By.xpath(".//div[@data-field='status']//span"));
				String status = statusCell.getText().trim();

				if (status.equalsIgnoreCase("In Progress")) {

					pickNumbers = currentPick;
					pickFound = true;

					System.out.println("Found PICK: " + pickNumbers + " | Status: " + status);

					// Click on PICK NUMBER
					pickCell.click();
					break;
				}
			}

			if (!pickFound) {
				Assert.fail("No PICK found with status In Progress");
			}

			// ===============STEP 2: PICK DETAILS PAGE – MULTIPLE PRODUCTS=============//
			wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.xpath("//div[@data-field='sku']")
					));

			// Get all product rows (exclude header row)
			List<WebElement> productRows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
					By.xpath("//div[@role='row' and @data-rowindex]")
					));

			System.out.println("Total Products Found: " + productRows.size());

			for (WebElement row : productRows) {

				// Get PICKED / TOTAL cell for this row
				WebElement pickedTotalCell = row.findElement(
						By.xpath(".//div[@data-field='quantity']")
						);

				String pickedTotalText = pickedTotalCell.getText().trim();
				System.out.println("Raw Picked/Total: " + pickedTotalText);

				// Clean text → keep only digits and '/'
				pickedTotalText = pickedTotalText.replaceAll("[^0-9/]", "");

				if (!pickedTotalText.contains("/")) {
					System.out.println("Skipping row – invalid Picked/Total value");
					continue;
				}

				String[] values = pickedTotalText.split("/");
				int picked = Integer.parseInt(values[0]);
				int total = Integer.parseInt(values[1]);

				if (picked >= total) {
					System.out.println("Row already completed: " + picked + "/" + total);
					continue;
				}

				int remaining = total - picked;
				System.out.println("Picking remaining " + remaining + " item(s)");

				// Pick button inside THIS row
				WebElement pickBtn = row.findElement(
						By.xpath(".//button[contains(@id,'pick')]")
						);

				for (int i = 1; i <= remaining; i++) {

					pickBtn.click();

					final int expectedPicked = picked + i;

					// Wait until row value updates
					wait.until(ExpectedConditions.textToBePresentInElement(
							pickedTotalCell,
							expectedPicked + "/" + total
							));

					System.out.println("✔ Picked " + expectedPicked + "/" + total);
				}
			}

			// ===============STEP 3: NAVIGATE BACK AND REFRESH============== //
			WebElement backArrow = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("pick-detail-back-button")
					));
			backArrow.click();

			Thread.sleep(5000);

			WebElement refreshBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("picks-refresh-button")
					));
			refreshBtn.click();

			Thread.sleep(5000);

			// ===============STEP 4: VERIFY STATUS ON PICK LIST PAGE=============== //
			List<WebElement> updatedRows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
					By.xpath("//div[@role='row' and @data-rowindex]")
					));

			boolean verified = false;
			JavascriptExecutor js = (JavascriptExecutor) driver;

			for (WebElement updatedRow : updatedRows) {

				WebElement pickCell = updatedRow.findElement(
						By.xpath(".//div[@data-field='pickNumber']")
						);

				if (!pickCell.getText().trim().equals(pickNumbers))
					continue;

				WebElement statusCell = updatedRow.findElement(
						By.xpath(".//div[@data-field='status']//span")
						);

				String actualStatus = statusCell.getText().trim();

				Assert.assertEquals(actualStatus,
						"Completed", "Status not updated on Pick List page");

				System.out.println("PICK VERIFIED: " + pickNumbers + " | Status: Completed");

				// ==============HIGHLIGHT COMPLETED ROW=============== //
				js.executeScript("arguments[0].scrollIntoView({block:'center'});", updatedRow);

				js.executeScript(
						"arguments[0].style.border='3px solid #00C853';" +
								"arguments[0].style.background='#E8F5E9';",
								updatedRow
						);

				// Optional: highlight status cell too
				js.executeScript(
						"arguments[0].style.border='2px solid #2E7D32';" +
								"arguments[0].style.fontWeight='bold';",
								statusCell
						);

				Thread.sleep(1200); // just for visual confirmation
				verified = true;
				break;
			}

			if (!verified) {
				Assert.fail("PICK not found after completion: " + pickNumbers);
			}

		} catch (Exception e) {
			Assert.fail("Error during pick automation: " + e.getMessage());
		}
	}

}
