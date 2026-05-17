package PurchaseOrder;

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

public class FilterPurchaseOrder extends BaseTest {

	WebDriverWait wait;
	JavascriptExecutor js;

	@BeforeMethod
	public void preSteps() throws Exception {
		wait = new WebDriverWait(driver, Duration.ofSeconds(120));
		js = (JavascriptExecutor) driver;

		util.login();
		util.NavigateToPurchaseOrdersTab();
	}

	@Test(priority = 0)
	public void verifyPurchaseOrdersTableAndFilters() throws Exception {

		wait.until(webDriver ->
		((JavascriptExecutor) webDriver)
		.executeScript("return document.readyState")
		.equals("complete"));

		// =======================VERIFY TABLE IS VISIBLE=================== //
		By tableLocator = By.xpath("//div[contains(@class,'MuiDataGrid-root')]");
		wait.until(ExpectedConditions.visibilityOfElementLocated(tableLocator));
		Assert.assertTrue(driver.findElement(tableLocator).isDisplayed(),
				"Purchase Orders table is not visible");

		System.out.println("Purchase Orders table is visible.");

		// ======================CAPTURE FIRST ROW PO NUMBER================== //
		By poNumberLocator = By.xpath(
				"//div[@role='gridcell' and @data-colindex='0' and @data-field='poNumber']");
		String poNumber = wait.until(
				ExpectedConditions.visibilityOfElementLocated(poNumberLocator))
				.getText()
				.trim();

		System.out.println("Captured PO Number: " + poNumber);

		// ========================CLICK EDIT ICON=================== //

		// Wait until at least one row is visible
		By firstRowLocate = By.xpath("(//div[@role='row' and contains(@class,'MuiDataGrid-row')])[1]");
		wait.until(ExpectedConditions.visibilityOfElementLocated(firstRowLocate));

		By editButtonLocator = By.xpath("(//button[contains(@id,'edit-po')])[1]");

		WebElement editButton = wait.until(
				ExpectedConditions.elementToBeClickable(editButtonLocator));
		js.executeScript("arguments[0].click();", editButton);


		// ==================WAIT FOR POPUP================= //
		By popupTitle = By.xpath("//h6[contains(text(),'Purchase Order Details')]");
		wait.until(ExpectedConditions.visibilityOfElementLocated(popupTitle));

		System.out.println("Edit Purchase Order popup opened.");

		// ======================FETCH SKU FROM POPUP================ //
		By skuLocator = By.xpath(
				"//table[contains(@class,'MuiTable-root')]//tbody/tr[1]/td[1]");

		String productSKU = wait.until(
				ExpectedConditions.visibilityOfElementLocated(skuLocator))
				.getText().trim();

		Assert.assertFalse(productSKU.isEmpty(),
				"SKU not fetched from Edit popup");

		System.out.println("Captured Product SKU: " + productSKU);

		// =====================CLOSE POPUP================== //
		By closeButtonLocator = By.id("custom-modal-close");
		wait.until(ExpectedConditions.elementToBeClickable(closeButtonLocator)).click();
		wait.until(ExpectedConditions.invisibilityOfElementLocated(popupTitle));

		System.out.println("Popup closed successfully.");

		// ========================FILTER BY PO NUMBER==================== //
		By poSearchField = By.id("poNumber-filter-field");
		WebElement poSearch = wait.until(
				ExpectedConditions.visibilityOfElementLocated(poSearchField));

		poSearch.clear();
		poSearch.sendKeys(poNumber);
		poSearch.sendKeys(Keys.ENTER);

		wait.until(ExpectedConditions.refreshed(
				ExpectedConditions.visibilityOfElementLocated(poNumberLocator)));

		String filteredPo = driver.findElement(poNumberLocator).getText().trim();

		Assert.assertEquals(filteredPo, poNumber,
				"PO Number filter failed");

		System.out.println("PO Number filter working correctly.");

		// =====================CLEAR FILTER (Correct Way for MUI)================ //

		Thread.sleep(6000);

		WebElement poSearchClear = wait.until(
				ExpectedConditions.elementToBeClickable(poSearchField));

		poSearchClear.click();
		poSearchClear.sendKeys(Keys.chord(Keys.CONTROL, "a"));
		poSearchClear.sendKeys(Keys.BACK_SPACE);
		poSearchClear.sendKeys(Keys.ENTER);

		wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(
				By.xpath("//div[contains(@class,'MuiDataGrid-row')]"), 1));

		System.out.println("Filter cleared successfully.");

		wait.until(ExpectedConditions.refreshed(
				ExpectedConditions.visibilityOfElementLocated(tableLocator)));

		// ========================FILTER BY SKU==================== //
		By skuSearchField = By.id("productSku-filter-field");
		WebElement skuSearch = wait.until(ExpectedConditions.visibilityOfElementLocated(skuSearchField));

		skuSearch.clear();
		skuSearch.sendKeys(productSKU);
		skuSearch.sendKeys(Keys.ENTER);

		// Wait until at least one row is visible after filtering
		By firstRowLocator = By.xpath("(//div[contains(@class,'MuiDataGrid-row')])[1]");
		wait.until(ExpectedConditions.visibilityOfElementLocated(firstRowLocator));

		System.out.println("Product SKU filter applied successfully. Table is showing results.");

		// ======================CLEAR FILTER====================== //
		Thread.sleep(6000);
		WebElement skuSearchClear = wait.until(ExpectedConditions.elementToBeClickable(skuSearchField));
		skuSearchClear.click();
		skuSearchClear.sendKeys(Keys.chord(Keys.CONTROL, "a"));
		skuSearchClear.sendKeys(Keys.BACK_SPACE);
		skuSearchClear.sendKeys(Keys.ENTER);

		// Wait until table has more than one row (filter cleared)
		wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(
				By.xpath("//div[contains(@class,'MuiDataGrid-row')]"), 1));

		System.out.println("Filter cleared successfully.");

		// Optional: wait for table fully refreshed
		wait.until(ExpectedConditions.visibilityOfElementLocated(firstRowLocator));


		// ======================STATUS FILTER========================= //
		String[] optionIds = {"option-1", "option-2", "option-3"}; // Pending, Partially Fulfilled, Fulfilled

		for (String optionId : optionIds) {

			// Locate and click the dropdown to open it
			By statusDropdownLocator = By.id("status-select");
			WebElement statusDropdown = wait.until(
					ExpectedConditions.elementToBeClickable(statusDropdownLocator));
			statusDropdown.click();

			// Click the correct option
			By optionLocator = By.id(optionId);
			WebElement optionElement = wait.until(
					ExpectedConditions.elementToBeClickable(optionLocator));
			optionElement.click();

			Thread.sleep(4000);

			// Wait for table rows to refresh (wait for at least 1 row)
			wait.until(ExpectedConditions.visibilityOfElementLocated(firstRowLocator));

			System.out.println("Status filter applied for option: " + optionId);
		}

		driver.navigate().refresh();
		Thread.sleep(3000);

		// =======================PAGINATION====================== //
		new WebDriverWait(driver, Duration.ofSeconds(120)).until(webDriver -> 
		((JavascriptExecutor) webDriver).executeScript("return document.readyState").equals("complete"));
		Thread.sleep(6000);
		By recordTextLocator = By.xpath("//p[contains(text(),' of ')]");
		By nextButtonLocator = By.xpath("//button[contains(@aria-label, 'Next')]");

		int totalRecords = 0;

		while (true) {
			WebElement recordTextElement = wait.until(ExpectedConditions.visibilityOfElementLocated(recordTextLocator));

			((JavascriptExecutor) driver).executeScript(
					"arguments[0].style.border='2px solid red'; arguments[0].style.backgroundColor='yellow';", 
					recordTextElement
					);

			String recordText = recordTextElement.getText();
			System.out.println("Record Text: " + recordText);

			String[] parts = recordText.split(" of ");
			if (parts.length < 2) {
				throw new Exception("Unable to parse record count from text: " + recordText);
			}
			int currentTotal = Integer.parseInt(parts[1].trim());
			totalRecords = currentTotal;

			List<WebElement> nextButtonList = driver.findElements(nextButtonLocator);
			if (nextButtonList.isEmpty() || !nextButtonList.get(0).isEnabled()) {
				break;
			}

			WebElement nextButton = nextButtonList.get(0);
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nextButton);
			nextButton.click();

			wait.until(ExpectedConditions.visibilityOfElementLocated(recordTextLocator));
		}

		System.out.println("Final Total Records: " + totalRecords);

		// column headers
		By columnHeaderLocator = By.xpath("//div[contains(@class, 'MuiDataGrid-topContainer')]//div[@role='columnheader']");

		wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[contains(@class, 'MuiDataGrid-topContainer')]")));

		List<WebElement> columnHeaders = driver.findElements(columnHeaderLocator);

		if (columnHeaders.isEmpty()) {
			throw new Exception("No column headers found on the page.");
		}

		// Print column names
		System.out.println("Column Names:");
		for (WebElement column : columnHeaders) {
			String columnName = column.getText().trim();
			if (!columnName.isEmpty()) {
				System.out.println(columnName);
			}
		}

		By firstRowLocat = By.xpath("//div[contains(@class, 'MuiDataGrid-row') and @data-rowindex='0']");
		wait.until(ExpectedConditions.visibilityOfElementLocated(firstRowLocat));

		WebElement firstRow = driver.findElement(firstRowLocat);

		((JavascriptExecutor) driver).executeScript(
				"arguments[0].style.border='2px solid blue'; arguments[0].style.backgroundColor='lightgreen';", 
				firstRow
				);

		// Locate all cells in the first row
		List<WebElement> firstRowCells = firstRow.findElements(By.xpath(".//div[contains(@class, 'MuiDataGrid-cell')]"));

		if (firstRowCells.isEmpty()) {
			throw new Exception("No cells found in the first row.");
		}

		// Print the data from each cell
		System.out.println("First Row Data:");
		for (WebElement cell : firstRowCells) {
			String cellData = cell.getText().trim();
			System.out.println(cellData.isEmpty() ? "(Empty Cell)" : cellData);
		}
	}
}
