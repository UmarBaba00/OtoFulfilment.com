package Order;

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

public class AddIdentifier extends BaseTest {
	
	private String generatedIdentifierName;

	WebDriverWait wait;
	JavascriptExecutor js;

	String mainWindowHandle;

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.navigateToOrdersTab();
	}

	public String addIdentifer() throws Exception {

		String identifierName = null;


		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// 1. Clicking on Manage Identifier Button
			System.out.println("Clicking on Manage Identifier Button");
			WebElement manageIdentifierBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("manage-identifiers-button")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", manageIdentifierBtn);
			Thread.sleep(500);
			manageIdentifierBtn.click();

			Thread.sleep(2000);

			// Handle popup window
			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// 2. Clicking on Add Button
			System.out.println("Clicking on Add Button");
			WebElement addNewBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("add-identifier-toggle-button")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addNewBtn);
			Thread.sleep(500);
			addNewBtn.click();

			// 3. Enter Identifer Name
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			// Generate random name
			generatedIdentifierName = "Auto_" + new Random().nextInt(10000);
			System.out.println("Entering Name");
			WebElement nameField = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("identifier-name-input")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nameField);
			nameField.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			String name = generatedIdentifierName;
			nameField.sendKeys(name);
			identifierName = name;
			System.out.println("Identifier Name is: " + identifierName);

			// 4. Wait for Upload button and click it (if required)
			WebElement uploadBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("identifier-image-upload-button")));
			//			uploadBtn.click();

			// Locate the hidden file input (IMPORTANT)
			WebElement fileInput = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("//input[@type='file']")));

			// Provide full image path
			String imagePath = "C:\\Users\\admin\\Downloads\\images.jfif";
			fileInput.sendKeys(imagePath);
			System.out.println("Image path sent to file input");

			// 5. Click on Save button
			WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("identifier-save-button")));
			wait.until(driver -> saveBtn.isEnabled());

			System.out.println("Clicking on Save Button");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", saveBtn);
			saveBtn.click();

			// 6 Verify success message
			WebElement successMsg = wait.until(
					ExpectedConditions.presenceOfElementLocated(
							By.xpath("//div[contains(text(),'Identifier created successfully')]")));

			String actualMsg = successMsg.getText().trim();
			String expectedMsg = "Identifier created successfully";

			Assert.assertEquals(actualMsg, expectedMsg, "Success message mismatch!");

			System.out.println("Identifier created successfully!. Message displayed: " + actualMsg);

			// 7. Search Identifier Using Name
			wait = new WebDriverWait(driver, Duration.ofSeconds(280));
			System.out.println("Searching Identifier Using Name...");

			WebElement searchIdentifier = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("search-identifiers")
					));
			searchIdentifier.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			searchIdentifier.sendKeys(identifierName);

		} catch (Exception e) {
			System.err.println("Error during Add Identifier: " + e.getMessage());
		}
		return identifierName;
	}

	@Test(priority = 0)
	public void addIdentiferTest() throws Exception {
		String IName = addIdentifer();
		System.out.println("Returned Identifer Name in Test: " + IName);
		Assert.assertNotNull(IName, "Identifer Name should not be null");
	}
}
