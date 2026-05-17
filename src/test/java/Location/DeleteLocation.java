package Location;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class DeleteLocation extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToLocationTab();
	}

	@Test(priority = 0)
	public void deleteLocation() throws Exception {

		Thread.sleep(2000);

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(40));
		boolean isDeleted = false;

		List<WebElement> rows = wait.until(
				ExpectedConditions.presenceOfAllElementsLocatedBy(
						By.xpath("//div[@role='row' and @data-rowindex]")
						)
				);

		for (int i = 0; i < rows.size(); i++) {

			try {
				// Re-locate row every time (stale-safe)
				WebElement row = wait.until(
						ExpectedConditions.presenceOfElementLocated(
								By.xpath("//div[@role='row' and @data-rowindex='" + i + "']")
								)
						);

				WebElement defaultCheckbox = row.findElement(
						By.xpath(".//input[@type='checkbox']")
						);

				boolean isDefault = defaultCheckbox.isSelected();
				System.out.println("Row " + i + " | Default Location: " + isDefault);

				// Skip default location
				if (isDefault) {
					continue;
				}

				// Hover row to render action buttons
				Actions actions = new Actions(driver);
				actions.moveToElement(row).pause(Duration.ofMillis(500)).perform();

				// Scroll horizontally to Actions column
				WebElement scroller = driver.findElement(
						By.cssSelector(".MuiDataGrid-virtualScroller")
						);
				((JavascriptExecutor) driver).executeScript(
						"arguments[0].scrollLeft = arguments[0].scrollWidth",
						scroller
						);

				// Build dynamic delete button ID
				By deleteBtnBy = By.id("delete-row-" + i + "-button");

				WebElement deleteBtn = wait.until(
						ExpectedConditions.elementToBeClickable(deleteBtnBy)
						);

				if (!deleteBtn.isEnabled()) {
					continue;
				}

				deleteBtn.click();

				// Confirm delete popup
				WebElement confirmDelete = wait.until(
						ExpectedConditions.elementToBeClickable(
								By.xpath("//button[normalize-space()='Delete']")
								)
						);
				confirmDelete.click();

				// Verify success message
				WebElement successMsg = wait.until(
						ExpectedConditions.visibilityOfElementLocated(
								By.xpath("//*[contains(text(),'Location deleted successfully')]")
								)
						);

				Assert.assertTrue(successMsg.isDisplayed());
				System.out.println("✅ Location deleted successfully (Row " + i + ")");
				isDeleted = true;
				break;

			} catch (org.openqa.selenium.StaleElementReferenceException e) {
				System.out.println("⚠ Stale element detected on row " + i + " – retrying...");
				i--; // retry same row
			}
		}

		if (!isDeleted) {
			Assert.fail("No non-default location found for deletion.");
		}
	}
}
