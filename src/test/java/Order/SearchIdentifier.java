package Order;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class SearchIdentifier extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.navigateToOrdersTab();
	}

	@Test(priority = 0)
	public void searchIdentifier() throws Exception {

		try {

			wait = new WebDriverWait(driver, Duration.ofSeconds(120));
			JavascriptExecutor js = (JavascriptExecutor) driver;

			By dropdownLocator = By.id("identifiers-autocomplete-field");
			By optionLocator = By.xpath("//li[contains(@id,'identifiers-autocomplete-option')]");

			By firstRowLocator = By.xpath("(//div[@role='row' and @data-id])[1]");

			// ====================== Select First Identifier ===================== //

			WebElement filterDP = wait.until(ExpectedConditions.elementToBeClickable(dropdownLocator));

			js.executeScript("arguments[0].scrollIntoView(true);", filterDP);

			filterDP.click();

			List<WebElement> options;

			try {
				options = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(optionLocator));
			} catch (TimeoutException e) {
				Assert.fail("Identifier dropdown returned no options. Cannot select first identifier.");
				return;
			}

			if (options.size() < 1) {
				Assert.fail("Identifier dropdown returned no options. Cannot select first identifier.");
			}

			WebElement firstOption = options.get(0);

			String firstSelectedText = firstOption.getText().trim();

			firstOption.click();

			System.out.println("First Identifier Selected: " + firstSelectedText);

			wait.until(ExpectedConditions.invisibilityOf(firstOption));

			// ===================== Select Second Identifier ===================== //

			filterDP = wait.until(ExpectedConditions.elementToBeClickable(dropdownLocator));

			filterDP.click();

			try {
				options = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(optionLocator));
			} catch (TimeoutException e) {
				Assert.fail("Identifier dropdown did not load options for second selection.");
				return;
			}

			if (options.size() < 2) {
				Assert.fail("Identifier dropdown returned less than 2 options. Cannot select second identifier.");
			}

			WebElement secondOption = options.get(1);

			String secondSelectedText = secondOption.getText().trim();

			secondOption.click();

			System.out.println("Second Identifier Selected: " + secondSelectedText);

			// ===================== Wait For Grid Update ===================== //

			wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
					By.xpath("(//div[@role='row' and @data-id])[1]//div[@role='gridcell' and @data-field='identifiers']//*[@aria-label]")));

			// ===================== Wait for First Row ===================== //

			WebElement firstRow =
					wait.until(ExpectedConditions.visibilityOfElementLocated(firstRowLocator));

			WebElement identifierColumn = firstRow.findElement(
					By.xpath(".//div[@role='gridcell' and @data-field='identifiers']"));

			js.executeScript(
					"arguments[0].style.border='3px solid red'; arguments[0].style.backgroundColor='yellow';",
					identifierColumn);

			// ===================== Get Identifier Elements ===================== //

			List<WebElement> identifierElements =
					identifierColumn.findElements(By.xpath(".//*[@aria-label]"));

			boolean isMatch = false;

			for (WebElement element : identifierElements) {

				String ariaText = element.getAttribute("aria-label").trim();

				System.out.println("Found Identifier (aria-label): [" + ariaText + "]");

				if (ariaText.equalsIgnoreCase(firstSelectedText) ||
						ariaText.equalsIgnoreCase(secondSelectedText) ||
						ariaText.contains(firstSelectedText) ||
						ariaText.contains(secondSelectedText)) {

					js.executeScript(
							"arguments[0].style.border='3px solid green'; arguments[0].style.backgroundColor='lightgreen';",
							element);

					isMatch = true;

					break;
				}
			}

			// ===================== Assertion ===================== //

			Assert.assertTrue(
					isMatch,
					"Test Failed: None of the selected identifiers found in first record. Selected identifiers: ["
							+ firstSelectedText + ", " + secondSelectedText + "]"
					);

			System.out.println("Test Passed: At least one selected identifier is present.");

		} catch (Exception e) {

			System.err.println("Error during identifier validation: " + e.getMessage());

			throw e;
		}
	}
}