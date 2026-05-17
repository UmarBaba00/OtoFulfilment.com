package ShippingService;

import java.time.Duration;
import java.util.Random;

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

public class AddShippingService extends BaseTest {


	@BeforeMethod
	public void preSteps() throws Exception {

		util.login();
		wait = new WebDriverWait(driver, Duration.ofSeconds(120));
		util.NavigateToShippingServiceTab();
	}

	public String addShippingService() throws Exception {


		String randomShippingServiceName = null;
		String shippingServiceName = null;

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// ================= WAIT FOR PAGE LOAD =================
			wait.until(webDriver ->
			((JavascriptExecutor) webDriver)
			.executeScript("return document.readyState")
			.equals("complete")
					);


			// Click on Add Shipping Service Button
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Clicking on Add Shipping Service button");
			WebElement addShippingServiceBtn = wait.until(
					ExpectedConditions.elementToBeClickable(By.id("add-shipping-service-button"))
					);
			addShippingServiceBtn.click();

			Thread.sleep(2000);

			// Handle popup window
			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// Generate random bin name
			randomShippingServiceName = "Test-" + String.format("%05d", new Random().nextInt(100000));
			System.out.println("Generated Shipping Service Name: " + randomShippingServiceName);

			// Bin Name
			WebElement name = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipping-service-name"))
					);
			name.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			name.sendKeys(randomShippingServiceName);
			System.out.println("Random Shipping Service name entered: " + randomShippingServiceName);

			shippingServiceName = randomShippingServiceName;

			// Click on Add Mapping Btn
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Clicking on Add Mapping button");
			WebElement addMappingBtn = wait.until(
					ExpectedConditions.elementToBeClickable(By.id("add-mapping-row-button"))
					);
			addMappingBtn.click();


			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking on Courier Integration Dropdown");
			WebElement courierIntegrationDP = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("mapping-courier-select-0")
					));
			courierIntegrationDP.click();

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Selecting Courier");
			WebElement selectCourier = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("option-1")
					));
			selectCourier.click();

			/* Wait for React UI update */
			Thread.sleep(2000);


			/* Click Service Code Dropdown using JavaScript */
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking on Service Code Dropdown");

			WebElement serviceCodeDP = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("mapping-service-select-0")
					));

			// wait until element is actually clickable
			wait.until(ExpectedConditions.elementToBeClickable(serviceCodeDP));

			JavascriptExecutor js = (JavascriptExecutor) driver;
			js.executeScript("arguments[0].scrollIntoView({block:'center'});", serviceCodeDP);
			js.executeScript("arguments[0].click();", serviceCodeDP);


			/* Click Service Code Dropdown using JavaScript */
			Thread.sleep(2000);
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking on Service Code Dropdown");

			WebElement serviceCodeDPAgain = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("mapping-service-select-0")
					));

			// wait until element is actually clickable
			wait.until(ExpectedConditions.elementToBeClickable(serviceCodeDPAgain));

			js.executeScript("arguments[0].scrollIntoView({block:'center'});", serviceCodeDPAgain);
			js.executeScript("arguments[0].click();", serviceCodeDPAgain);


			/* Select Service Code */
			wait = new WebDriverWait(driver, Duration.ofSeconds(120));
			System.out.println("Selecting Service Code");

			WebElement selectServiceCode = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("option-0")
					));

			selectServiceCode.click();

			// Click on Add Mapping Btn
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Clicking on Create Shipping Service button");
			WebElement createShippingServiceBtn = wait.until(
					ExpectedConditions.elementToBeClickable(By.id("add-shipping-service-submit-button"))
					);
			createShippingServiceBtn.click();


			// Verify success message
			// Wait until success message text appears
			By successLocator = By.xpath("//div[contains(text(),'Shipping service created successfully')]");
			wait.until(ExpectedConditions.textToBePresentInElementLocated(
					successLocator, "Shipping service created successfully"
					));

			WebElement successMsg = wait.until(
					ExpectedConditions.visibilityOfElementLocated(successLocator)
					);

			String successText = successMsg.getText().trim();
			String expectedMsg = "Shipping service created successfully";

			Assert.assertEquals(successText, expectedMsg,
					"Success message mismatch! Expected: " + expectedMsg + " but Found: " + successText);

			// Print success message
			System.out.println("Shipping service created successfully. Message displayed: " + successText);

			// Switch back to the main window
			driver.switchTo().window(mainWindowHandle);
			Thread.sleep(3000);

			// Search Shipping Service using Name
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Search Shipping Service");
			WebElement searchShippingService = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("search-filter-field")
					));
			searchShippingService.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			searchShippingService.sendKeys(shippingServiceName);


		} catch (Exception e) {
			System.err.println("Error during product edit: " + e.getMessage());
		}

		return shippingServiceName;
	}

	@Test(priority = 0)
	public void shippingService() throws Exception {
		addShippingService();
	}

}
