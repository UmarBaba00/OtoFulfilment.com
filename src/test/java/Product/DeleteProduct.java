package Product;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class DeleteProduct extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToInventoryTab();
	}


	@Test(priority = 0)
	public void deleteProduct() throws Exception {   

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// 1. Fetch SKU from the first row
			System.out.println("Fetching SKU from first row");
			WebElement skuElement = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("(//div[@role='row' and @data-rowindex='0']//div[@data-field='sku'])[1]")
					));
			String skuToDelete = skuElement.getText().trim();
			System.out.println("SKU to delete: " + skuToDelete);

			System.out.println("Resetting vertical scroll to top");
			WebElement tableContainer = driver.findElement(
					By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]")
					);
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollTop = 0;", tableContainer);
			Thread.sleep(500);

			System.out.println("Scrolling right to reveal Delete icon");
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollLeft = arguments[0].scrollWidth;", tableContainer);
			Thread.sleep(500);

			// 3. Click on Delete Icon against the selected row
			System.out.println("Clicking on Delete Icon for SKU: " + skuToDelete);

			WebElement deleteIcon = wait.until(
					ExpectedConditions.presenceOfElementLocated(
							By.id("delete-row-0-button")
							)
					);

			// Center + JS click (avoids interception)
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollIntoView({block:'center'});",
					deleteIcon
					);
			Thread.sleep(300);

			((JavascriptExecutor) driver).executeScript(
					"arguments[0].click();", deleteIcon
					);


			// 3. Confirm Delete in the popup
			System.out.println("Confirming deletion in popup");
			WebElement confirmDeleteButton = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//button[normalize-space()='Delete']")
					));
			confirmDeleteButton.click();

			// 4. Wait for success message
			wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.xpath("//*[contains(text(),'Product Deleted Successfully')]")
					));
			System.out.println("✅ Product deleted successfully: " + skuToDelete);

			// 5. Search for the deleted SKU
			System.out.println("Verifying that SKU no longer exists");
			WebElement filterBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//button[contains(.,'Filter')]")
					));
			filterBtn.click();

			WebElement searchSKU = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("search-filter-field")
					));
			searchSKU.clear();
			searchSKU.sendKeys(skuToDelete);

			Thread.sleep(2000);

			List<WebElement> skuResults = driver.findElements(By.xpath("//div[@data-field='sku' and text()='" + skuToDelete + "']"));
			if (skuResults.isEmpty()) {
				System.out.println("SKU '" + skuToDelete + "' is not present in the Product Table (as expected).");
			} else {
				System.err.println("SKU '" + skuToDelete + "' still exists in the Product Table.");
			}

		} catch (Exception e) {
			System.err.println("Error during product deletion: " + e.getMessage());
		}
	}

}
