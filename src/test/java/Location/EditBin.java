package Location;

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

public class EditBin extends BaseTest {

	// ✅ Class-level variables to store updated values
	String updatedBinName;

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToLocationTab();

		wait = new WebDriverWait(driver, Duration.ofSeconds(120));
	}


	@Test(priority = 0)
	public void editBin() throws Exception {

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			
			// Call the helper method directly
			AddBin addBinHelper = new AddBin();
			addBinHelper.driver = this.driver; // share the same driver
			addBinHelper.wait = this.wait;
			addBinHelper.util = this.util;

			// Get the newly created bin (throws on failure)
			String binName = addBinHelper.addBin();
			System.out.println("The newly created bin name is: " + binName); 

			// 3. Click on Edit Icon against the selected bin
			System.out.println("Clicking on Edit Icon: ");
			WebElement editIcon = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("edit-bin-0-button")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", editIcon);
			wait.until(ExpectedConditions.elementToBeClickable(editIcon)).click();

			Thread.sleep(2000);

			// Handle popup window
			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// Generate random Bin Name
			String randomBin = "Test-" + String.format("%05d", new Random().nextInt(100000));
			System.out.println("Generated Bin: " + randomBin);
			
			updatedBinName = randomBin;

			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Entering Updated Bin");

			WebElement bin = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("update-bin-name")
					));

			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", bin);
			bin.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			bin.sendKeys(updatedBinName);
			System.out.println("Random bin entered: " + updatedBinName);

			Thread.sleep(2000);

			// Search Product Using SKU
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Searching Product Using SKU...");

			WebElement searchProduct = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("product-search-input")
					));
			searchProduct.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			searchProduct.sendKeys("SKU-");

			// Click First ADD Button
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking Add Button");
			WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("product-search-button-add")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addBtn);
			Thread.sleep(500);
			addBtn.click();

			// Click on Update Bin Btn
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Clicking on Update button");
			WebElement updateBinBtn = wait.until(
					ExpectedConditions.elementToBeClickable(By.id("update-bin-submit"))
					);
			updateBinBtn.click();

			// Verify success message
			By successLocator = By.xpath("//div[contains(text(),'Bin updated successfully')]");
			wait.until(ExpectedConditions.textToBePresentInElementLocated(
					successLocator, "Bin updated successfully"
					));

			WebElement successMsg = wait.until(
					ExpectedConditions.visibilityOfElementLocated(successLocator)
					);

			String successText = successMsg.getText().trim();
			String expectedMsg = "Bin updated successfully";

			Assert.assertEquals(successText, expectedMsg,
					"Success message mismatch! Expected: " + expectedMsg + " but Found: " + successText);

			// Print success message
			System.out.println("Bin updated successfully. Message displayed: " + successText);

			// Switch back to the main window
			driver.switchTo().window(mainWindowHandle);
			Thread.sleep(3000);


			// Search updated Bin
			WebElement searchBin = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("bin-search-input")
					));
			searchBin.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			searchBin.sendKeys(updatedBinName);

			Thread.sleep(2000);
			// 3. Click on Edit Icon against the selected row
			System.out.println("Clicking on Edit Icon for Searched Bin: ");
			WebElement editIconAgain = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("edit-bin-0-button")
					));
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].click();", editIconAgain
					);


			// Switch to popup window again
			String mainWindowHandle2 = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle2)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// Fetch values from input field after reopening the Edit form
			// Bin
			WebElement binField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("update-bin-name"))
					);
			String actualBinName = binField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", binField);


			// Step 5: Print and Verify with assertions
			System.out.println("---- Verifying Updated Values ----");
			System.out.println("Expected Bin: " + updatedBinName + " | Actual: " + actualBinName);


			// Compare with stored values
			System.out.println("---- Verifying All Saved Values ----");
			Assert.assertEquals(actualBinName, updatedBinName, "Bin Name mismatch!");

			System.out.println("Updated Bin Name values verified successfully!");


		} catch (Exception e) {
			System.err.println("Error during bin edit: " + e.getMessage());
			Assert.fail("Error during bin edit: " + e.getMessage(), e);
		}
	}

}
