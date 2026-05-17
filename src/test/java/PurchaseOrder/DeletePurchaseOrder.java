package PurchaseOrder;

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

public class DeletePurchaseOrder extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToPurchaseOrdersTab();
	}

	@Test(priority = 0)
	public void deletePurchaseOrder() throws Exception {

		wait = new WebDriverWait(driver, Duration.ofSeconds(60));
		boolean pendingFound = false;
		String poNumberToDelete = null;

		driver.navigate().refresh();

		// Get all rows
		List<WebElement> rows = wait.until(
				ExpectedConditions.presenceOfAllElementsLocatedBy(
						By.xpath("//div[@role='row' and @data-rowindex]")
						)
				);

		// Step 1: Find first Pending Purchase Order
		for (int i = 0; i < rows.size(); i++) {

			String rowIndex = String.valueOf(i);

			WebElement poNumberElement = wait.until(
					ExpectedConditions.presenceOfElementLocated(
							By.xpath("//div[@role='row' and @data-rowindex='" + rowIndex +
									"']//div[@data-field='poNumber']")
							)
					);

			WebElement statusElement = wait.until(
					ExpectedConditions.presenceOfElementLocated(
							By.xpath("//div[@role='row' and @data-rowindex='" + rowIndex +
									"']//div[@data-field='status']//span")
							)
					);

			String statusText = statusElement.getText().trim();
			String poNumberText = poNumberElement.getText().trim();

			System.out.println("Row " + rowIndex + 
					" => PO: " + poNumberText + 
					" | Status: " + statusText);

			if (statusText.equalsIgnoreCase("pending")) {
				pendingFound = true;
				poNumberToDelete = poNumberText;
				break;
			}
		}

		// Step 2: If no Pending found → Create one
		if (!pendingFound) {

			System.out.println("No Pending PO found. Creating new Purchase Order...");

			AddPurchaseOrder addPO = new AddPurchaseOrder();
			addPO.driver = this.driver;
			addPO.wait = this.wait;
			addPO.util = this.util;

			poNumberToDelete = addPO.addPurchaseOrder();

			Assert.assertNotNull(poNumberToDelete,
					"Failed to create Purchase Order for deletion.");

			driver.navigate().refresh();
		}

		System.out.println("Deleting Purchase Order: " + poNumberToDelete);

		// Step 3: Locate PO row using PO Number
		WebElement deleteButton = wait.until(
				ExpectedConditions.elementToBeClickable(
						By.xpath("//div[@data-field='poNumber' and text()='" + poNumberToDelete + "']" +
								"/ancestor::div[@role='row']//button[contains(@id,'delete-po')]")
						)
				);

		((JavascriptExecutor) driver)
		.executeScript("arguments[0].scrollIntoView({block:'center'});", deleteButton);

		deleteButton.click();

		// Confirm Delete
		WebElement confirmDelete = wait.until(
				ExpectedConditions.elementToBeClickable(
						By.id("delete-integration-button-submit")
						)
				);
		confirmDelete.click();

		// Verify Success Message
		WebElement successMsg = wait.until(
				ExpectedConditions.visibilityOfElementLocated(
						By.xpath("//div[contains(text(),'Purchase Order deleted successfully')]")
						)
				);

		Assert.assertEquals(
				successMsg.getText().trim(),
				"Purchase Order deleted successfully"
				);

		System.out.println("Purchase Order deleted successfully.");
	}
}
