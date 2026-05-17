package Picks;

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

public class ViewPickList extends BaseTest {

	WebDriverWait wait;
	JavascriptExecutor js;

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToPicksTab();
		wait = new WebDriverWait(driver, Duration.ofSeconds(120));
		js = (JavascriptExecutor) driver;
	}

	@Test(priority = 0)
	public void viewPicksListAndDetailPage() throws Exception {

		wait.until(driver ->
		js.executeScript("return document.readyState").equals("complete"));
		Thread.sleep(5000);

		// ===============================
		// PICKS LIST PAGE
		// ===============================
		readAndHighlightGridData("PICKS LIST PAGE", true);

		// ===============================
		// WAIT FOR DETAIL PAGE
		// ===============================
		By detailPageUniqueElement =
				By.xpath("//form | //div[contains(@class,'MuiPaper')]");

		wait.until(ExpectedConditions.visibilityOfElementLocated(detailPageUniqueElement));
		Thread.sleep(3000);

		// ===============================
		// PICK DETAILS PAGE
		// ===============================
		readAndHighlightGridData("PICK DETAILS PAGE", false);
	}

	// =========================================================
	// REUSABLE METHOD FOR MUI DATAGRID
	// =========================================================
	public void readAndHighlightGridData(String pageName, boolean clickFirstRow)
			throws Exception {

		System.out.println("\n===============================");
		System.out.println(pageName);
		System.out.println("===============================");

		/* =========================TOTAL RECORDS========================== */
		By recordTextLocator = By.xpath("//p[contains(text(),' of ')]");

		WebElement recordTextElement =
				wait.until(ExpectedConditions.visibilityOfElementLocated(recordTextLocator));

		js.executeScript(
				"arguments[0].style.border='3px solid red';" +
						"arguments[0].style.backgroundColor='yellow';",
						recordTextElement
				);

		int totalRecords =
				Integer.parseInt(recordTextElement.getText().split(" of ")[1].trim());

		System.out.println("Total Records: " + totalRecords);

		/* =========================COLUMN HEADERS========================== */
		By columnHeaderLocator =
				By.xpath("//div[@role='columnheader' and @aria-colindex]");

		List<WebElement> columnHeaders =
				wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(columnHeaderLocator));

		System.out.println("\nColumn Names:");
		for (WebElement header : columnHeaders) {
			js.executeScript(
					"arguments[0].style.border='2px solid blue';" +
							"arguments[0].style.backgroundColor='#e0f2fe';",
							header
					);
			System.out.println(header.getText().trim());
		}

		/* =========================FIRST ROW========================== */
		By firstRowLocator =
				By.xpath("//div[contains(@class,'MuiDataGrid-row') and @data-rowindex='0']");

		WebElement firstRow =
				wait.until(ExpectedConditions.visibilityOfElementLocated(firstRowLocator));

		if (clickFirstRow) {
			firstRow.click();
		}

		js.executeScript(
				"arguments[0].style.border='3px solid green';" +
						"arguments[0].style.backgroundColor='#dcfce7';",
						firstRow
				);

		/* =========================FIRST ROW DATA (FIXED)========================== */
		List<WebElement> firstRowCells =
				firstRow.findElements(By.xpath(".//div[contains(@class,'MuiDataGrid-cell')]"));

		System.out.println("\nFirst Row Data (Column → Value):");

		for (WebElement header : columnHeaders) {

			String columnName = header.getText().trim();

			// Skip checkbox / empty header
			if (columnName.isEmpty()) {
				continue;
			}

			String headerColIndex = header.getAttribute("aria-colindex");
			WebElement matchingCell = null;

			for (WebElement cell : firstRowCells) {
				if (headerColIndex.equals(cell.getAttribute("aria-colindex"))) {
					matchingCell = cell;
					break;
				}
			}

			if (matchingCell == null) {
				System.out.println(columnName + " → (No matching cell)");
				continue;
			}

			js.executeScript(
					"arguments[0].style.border='2px solid orange';",
					matchingCell
					);

			/* =========================ACTION COLUMN HANDLING========================== */
			if (columnName.equalsIgnoreCase("ACTIONS")) {

				if (pageName.equals("PICKS LIST PAGE")) {

					boolean printIconPresent =
							!matchingCell.findElements(By.xpath(".//*[name()='svg']")).isEmpty();

					System.out.println("ACTIONS → Print Invoice Icon : "
							+ (printIconPresent ? "Present" : "Not Present"));

				} else if (pageName.equals("PICK DETAILS PAGE")) {

					boolean addButtonPresent =
							!matchingCell.findElements(By.xpath(".//button")).isEmpty();

					System.out.println("ACTIONS → ADD Button : "
							+ (addButtonPresent ? "Present" : "Not Present"));
				}

			} else {
				String cellValue = matchingCell.getText().trim();
				System.out.println(
						columnName + " → " +
								(cellValue.isEmpty() ? "(Empty)" : cellValue)
						);
			}
		}

		System.out.println("Validation completed for " + pageName);
	}
}
