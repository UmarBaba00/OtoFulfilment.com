package Order;

import java.time.Duration;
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

public class DeleteIdentifier extends BaseTest {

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
			System.out.println("Locating Delete Icon");
			WebElement deleteIcon = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("delete-order-identifier")
					));

			// Scroll to CENTER of viewport (avoids header overlap)
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollIntoView({block:'center', inline:'center'});",
					deleteIcon
					);
			Thread.sleep(500);
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", deleteIcon);

			Thread.sleep(2000);

			// Switch to popup window
			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}
			
			// Click Delete Button on Popup
			WebElement deleteBtnPopup = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("delete-integration-button-submit")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", deleteBtnPopup);
			Thread.sleep(500);
			deleteBtnPopup.click();

			// Verify success message
			WebElement successMsg = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("//div[contains(@class,'MuiAlert-message')]")
					));
			String successText = successMsg.getText().trim();

			String expectedMsg = "Identifier deleted successfully";
			Assert.assertEquals(successText, expectedMsg, 
					"Success message mismatch! Expected: " + expectedMsg + " but Found: " + successText);

			System.out.println("Identifier deleted successfully. Message displayed: " + successText);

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
			searchIdentifier.sendKeys(identifierName);

		} catch (Exception e) {
			System.err.println("Error during delete Identifier: " + e.getMessage());
		}
	}
}

