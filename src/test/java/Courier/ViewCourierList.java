package Courier;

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

public class ViewCourierList extends BaseTest {
	
	@BeforeMethod
    public void preSteps() throws Exception {
		util.login();
		util.NavigateToCourierTab();
    }


	@Test(priority = 0)
	public void viewMarketplaces() throws Exception {
		
		Thread.sleep(3000);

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

		By firstRowLocator = By.xpath("//div[contains(@class, 'MuiDataGrid-row') and @data-rowindex='0']");
		wait.until(ExpectedConditions.visibilityOfElementLocated(firstRowLocator));

		WebElement firstRow = driver.findElement(firstRowLocator);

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
