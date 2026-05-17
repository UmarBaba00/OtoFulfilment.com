package Order;

import java.time.Duration;
import java.util.List;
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

public class EditIdentifier extends BaseTest {

	private String generatedIdentifierName;
	// Class level variables to store entered values
	String updatedIdentifierName;


	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.navigateToOrdersTab();
	}

	@Test
	public void editOrder() throws Exception {

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// Call the helper method directly
			AddIdentifier addIdentifierHelper = new AddIdentifier();
			addIdentifierHelper.driver = this.driver; // share the same driver
			addIdentifierHelper.wait = this.wait;
			addIdentifierHelper.util = this.util;

			// Get the newly added identifier name
			String identifierName = addIdentifierHelper.addIdentifer();
			System.out.println("The Identifier Name is: " + identifierName); 

			// If no Identifier Name was returned → click cancel and fail the test
			if (identifierName == null) {
				System.out.println("No Identifier found. Canceling Edit form...");
				Assert.fail("No enabled identifier found. Test aborted after canceling the edit form.");
				return; // stop execution
			}


			Thread.sleep(6000);

			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Locating Edit Icon");
			WebElement editIcon = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("edit-order-identifier")
					));

			// Scroll to CENTER of viewport (avoids header overlap)
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollIntoView({block:'center', inline:'center'});",
					editIcon
					);
			Thread.sleep(500);
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", editIcon);

			Thread.sleep(2000);

			// Switch to popup window
			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// Enter Identifier Name
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			// Generate random name
			generatedIdentifierName = "Auto_" + new Random().nextInt(10000);
			System.out.println("Entering Updated Identifier Name");
			WebElement nameField = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("update-identifier-name")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nameField);
			nameField.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedIdentifierName = generatedIdentifierName;
			nameField.sendKeys(updatedIdentifierName);
			System.out.println("Identifier Name is: " + updatedIdentifierName);

			//Select Icon
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Select Icon Color Dropdown");
			WebElement IconDP = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("update-identifier-icon-colour-select")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", IconDP);
			IconDP.click();

			System.out.println("Selecting Icon");
			WebElement selectIcon = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("update-identifier-icon-colour-select-0")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", selectIcon);
			Thread.sleep(500);
			selectIcon.click();

			// Click on Update Button
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking on Update Button");
			WebElement updateIdentifierBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("update-order-identifier-button")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", updateIdentifierBtn);
			updateIdentifierBtn.click();

			// Verify success message
			WebElement successMsg = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("//div[contains(@class,'MuiAlert-message')]")
					));
			String successText = successMsg.getText().trim();

			String expectedMsg = "Identifier updated successfully";
			Assert.assertEquals(successText, expectedMsg, 
					"Success message mismatch! Expected: " + expectedMsg + " but Found: " + successText);

			System.out.println("Identifier updated successfully. Message displayed: " + successText);

			// Switch back to the main window
			driver.switchTo().window(mainWindowHandle);
			Thread.sleep(6000);

			// Search Identifier Using Name
			wait = new WebDriverWait(driver, Duration.ofSeconds(280));
			System.out.println("Searching Identifier Using Name...");

			WebElement searchIdentifier = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("search-identifiers")
					));
			searchIdentifier.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			searchIdentifier.sendKeys(updatedIdentifierName);

			Thread.sleep(3000);
			System.out.println("Locating Edit Icon Again");
			WebElement editIconAgain = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("edit-order-identifier")
					));

			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollIntoView({block:'center', inline:'center'});",
					editIconAgain
					);
			Thread.sleep(500);
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", editIconAgain);

			Thread.sleep(2000);

			// Switch to popup window
			String mainWindowHandle1 = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle1)) {
					driver.switchTo().window(handle);
					break;
				}
			}
			
			// Fetch values from Name input fields after reopening the Edit form
			// Identifier Name
			String actualIdentifierName = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("update-identifier-name"))
					).getAttribute("value");



			// Print and Verify with assertions
			System.out.println("---- Verifying Updated Values ----");
			System.out.println("Expected Identifier Name: " + updatedIdentifierName + " | Actual: " + actualIdentifierName);


			// Compare with stored values
			System.out.println("---- Verifying All Saved Values ----");
			Assert.assertEquals(actualIdentifierName, updatedIdentifierName, "Identifier Name mismatch!");

			System.out.println("Updated Identifier Name value verified successfully!");

		} catch (Exception e) {
			System.err.println("Error during edit identifier: " + e.getMessage());
		}
	}
}

