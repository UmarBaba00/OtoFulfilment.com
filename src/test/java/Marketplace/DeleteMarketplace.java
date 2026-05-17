package Marketplace;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class DeleteMarketplace extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToMarketplaceTab();
	}

	// ================= MAIN TEST=================== //
	@Test(priority = 1)
	public void deleteNewlyCreatedMarketplace() throws Exception {

		MarketplaceIntegration integrationHelper = new MarketplaceIntegration();
		integrationHelper.driver = this.driver;
		integrationHelper.wait = new WebDriverWait(driver, Duration.ofSeconds(60));
		integrationHelper.util = this.util;

		// Create integration and get name
		String integrationName = integrationHelper.integrateMarketplace();
		integrationHelper.enterOtp();
		integrationHelper.selectAccount();

		Assert.assertNotNull(integrationName, "Integration Name is null");

		// Navigate back to Marketplace list
		util.NavigateToMarketplaceTab();
		driver.navigate().refresh();

		// Call helper delete method
		deleteMarketplaceByName(integrationName);
	}

	// ==================HELPER METHOD================= //
	public void deleteMarketplaceByName(String integrationName) throws Exception {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));

		System.out.println("Searching Integration Name: " + integrationName);

		// Locate row using integration name
		WebElement integrationRow = wait.until(
				ExpectedConditions.visibilityOfElementLocated(
						By.xpath("//div[@role='row']//div[@data-field='name' and text()='" 
								+ integrationName + "']/ancestor::div[@role='row']")
						)
				);

		// Highlight row (debugging)
		((JavascriptExecutor) driver).executeScript(
				"arguments[0].style.border='2px solid red'; arguments[0].style.backgroundColor='lightyellow';",
				integrationRow);

		// Click delete button inside same row
		WebElement deleteIcon = integrationRow.findElement(
				By.xpath(".//button[@aria-label='delete']"));

		((JavascriptExecutor) driver).executeScript(
				"arguments[0].scrollIntoView({block:'center'});", deleteIcon);

		deleteIcon.click();

		System.out.println("Clicked Delete Icon");

		// Confirm delete popup
		WebElement confirmDeleteBtn = wait.until(
				ExpectedConditions.elementToBeClickable(
						By.xpath("//button[normalize-space()='Delete']")
						)
				);

		confirmDeleteBtn.click();

		System.out.println("Clicked Confirm Delete");

		// Optional success validation (if message exists)
		WebElement successMsg = wait.until(
				ExpectedConditions.visibilityOfElementLocated(
						By.xpath("//div[contains(text(),'deleted successfully')]")
						)
				);

		Assert.assertTrue(successMsg.isDisplayed(),
				"Marketplace Integration was not deleted successfully.");

		System.out.println("Marketplace Integration deleted successfully.");
	}
}
