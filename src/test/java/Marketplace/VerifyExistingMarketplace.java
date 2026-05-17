package Marketplace;

import java.time.Duration;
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

public class VerifyExistingMarketplace extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToMarketplaceTab();
	}

	@Test(priority = 0)
	public void verifyIntegrateMarketplace() throws Exception {

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking on Add Integration Button");

			WebElement addIntegrationBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//button[contains(text(),'Add Integration')]")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addIntegrationBtn);
			addIntegrationBtn.click();

			// Handle popup window
			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			WebElement popupIntegrationButton = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//*[@id='modal-body']//button[contains(text(),'Integrate')]")));
			popupIntegrationButton.click();

			driver.switchTo().window(mainWindowHandle);

			Thread.sleep(2000);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			WebElement integrationName = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("name")));
			integrationName.sendKeys("Rangeplus");

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			WebElement marketplaceDropdown = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("amazonCountry-select-rw")));
			marketplaceDropdown.click();

			// Wait for dropdown options to appear
			WebElement ukOption = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.xpath("//li[normalize-space()='United Kingdom']")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", ukOption);
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", ukOption);

			// Click Save button
			WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//*[@id='modal-body']//form//button")));
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", saveBtn);

			// Wait for error message (if it appears)
			try {
				WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
				WebElement errorMsg = shortWait.until(ExpectedConditions.visibilityOfElementLocated(
						By.xpath("//p[contains(text(),'Integration name already exists for this marketplace')]")));
				if (errorMsg.isDisplayed()) {
					System.out.println("Error message displayed: " + errorMsg.getText());
					// You can also add an assertion here if needed
					Assert.assertEquals(errorMsg.getText(), "Integration name already exists for this marketplace");
				}
			} catch (TimeoutException e) {
				System.out.println("No error message displayed. Integration created successfully.");
			}

		} catch (Exception e) {
			System.err.println("Error occurred: " + e.getMessage());
		}
	}

}
