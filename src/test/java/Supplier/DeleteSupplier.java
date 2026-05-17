package Supplier;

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

public class DeleteSupplier extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToSupplierTab();
	}

	@Test(priority = 0)
	public void deleteSupplierWithNotDefaultStatus() throws Exception {

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// Get all Supplier Name cells
			List<WebElement> supplierNameCells = wait.until(
					ExpectedConditions.presenceOfAllElementsLocatedBy(
							By.xpath("//div[@role='gridcell' and @data-field='name']//p")
							)
					);

			// Get all Default / Not Default chips
			List<WebElement> defaultStatusCells = wait.until(
					ExpectedConditions.presenceOfAllElementsLocatedBy(
							By.xpath("//div[@role='gridcell' and @data-field='default']//span")
							)
					);

			boolean supplierFound = false;

			for (int i = 0; i < supplierNameCells.size(); i++) {

				String supplierName = supplierNameCells.get(i).getText().trim();
				String defaultStatus = defaultStatusCells.get(i).getText().trim();

				System.out.println(
						"Row " + i +
						" => Supplier: " + supplierName +
						" | Default Status: " + defaultStatus
						);

				// Check for Not Default supplier
				if (defaultStatus.equalsIgnoreCase("Not Default")) {

					supplierFound = true;
					System.out.println("Found Not Default Supplier: " + supplierName);
					
					// Click Delete button
					WebElement deleteBtn = wait.until(
					        ExpectedConditions.visibilityOfElementLocated(
					                By.id("supplier-" + i + "-delete-button")
					        )
					);

					// Click using JavaScript to avoid header interception
					((JavascriptExecutor) driver).executeScript(
					        "arguments[0].click();", deleteBtn
					);


					// Confirm Delete popup
					WebElement confirmDeleteBtn = wait.until(
							ExpectedConditions.elementToBeClickable(
									By.id("delete-integration-button-submit")
									)
							);
					confirmDeleteBtn.click();

					// Verify success message
					WebElement successMsg = wait.until(
							ExpectedConditions.presenceOfElementLocated(
									By.xpath("//div[contains(text(),'Supplier Deleted Successfully')]")
									)
							);

					String actualMsg = successMsg.getText().trim();
					String expectedMsg = "Supplier Deleted Successfully";

					Assert.assertEquals(
							actualMsg,
							expectedMsg,
							"Success message mismatch!"
							);

					System.out.println(
							"Supplier deleted successfully. Message displayed: " + actualMsg
							);

					break; // Stop after deleting first Not Default supplier
				}
			}

			// Fail test if no Not Default supplier found
			if (!supplierFound) {
				Assert.fail("No supplier found with 'Not Default' status.");
			}

		} catch (Exception e) {
			System.err.println("Error during supplier deletion: " + e.getMessage());
			throw e;
		}
	}
}
