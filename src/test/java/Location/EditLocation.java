package Location;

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

public class EditLocation extends BaseTest {

	// ✅ Class-level variables to store edited values
	String updatedLocationName;
	String updatedContactName;
	String updatedAddressLine1;
	String updatedAddressLine2;
	String updatedCity;
	String updatedCountry;
	String updatedState;
	String updatedPostCode;
	String updatedEmail;
	String updatedContactNumber;


	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToLocationTab();
	}

	public String editLocation() throws Exception {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		boolean isEditableRowFound = false;
		String randomLocationName = null;

		try {

			Thread.sleep(2000);
			// Fetch all rows
			List<WebElement> rows = wait.until(
					ExpectedConditions.presenceOfAllElementsLocatedBy(
							By.xpath("//div[@role='row' and @data-rowindex]")
							)
					);

			for (int i = 0; i < rows.size(); i++) {

				// Re-fetch row to avoid stale element issue
				WebElement currentRow = wait.until(
						ExpectedConditions.presenceOfElementLocated(
								By.xpath("//div[@role='row' and @data-rowindex='" + i + "']")
								)
						);

				String rowIndex = currentRow.getAttribute("data-rowindex");

				Thread.sleep(2000);

				// Check Default checkbox
				WebElement defaultCheckbox = currentRow.findElement(
						By.xpath(".//input[@type='checkbox']")
						);
				boolean isDefault = defaultCheckbox.isSelected();

				System.out.println("Row " + rowIndex + " | Default Location: " + isDefault);

				// Skip default location
				if (isDefault) {
					continue;
				}

				// Scroll horizontally to reveal Edit icon
				WebElement tableContainer = driver.findElement(
						By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]")
						);
				((JavascriptExecutor) driver).executeScript(
						"arguments[0].scrollLeft = arguments[0].scrollWidth", tableContainer
						);
				Thread.sleep(1000);

				// Click Edit icon
				WebElement editIcon = wait.until(
						ExpectedConditions.elementToBeClickable(
								By.id("edit-row-" + rowIndex + "-button")
								)
						);
				((JavascriptExecutor) driver).executeScript(
						"arguments[0].scrollIntoView({block:'center'});", editIcon
						);
				editIcon.click();

				System.out.println("Editing non-default location at row index: " + rowIndex);

				isEditableRowFound = true;
				break;
			}

			if (!isEditableRowFound) {
				Assert.fail("No non-default location found to edit.");
			}

			// ================= POPUP WINDOW =================

			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// Generate random location name
			randomLocationName = "Lhr-" + String.format("%05d", new Random().nextInt(100000));
			System.out.println("Generated Location Name: " + randomLocationName);

			updatedLocationName = randomLocationName;

			// Location Name
			WebElement lName = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("location-name"))
					);
			lName.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			lName.sendKeys(updatedLocationName);
			System.out.println("Random location entered: " + updatedLocationName);

			// Contact Name
			WebElement contactName = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("contact-name"))
					);
			contactName.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedContactName = "Hamza Ijaz Edit";
			contactName.sendKeys(updatedContactName);

			// Address Line 1
			WebElement addressLine1 = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("address-line-1"))
					);
			addressLine1.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedAddressLine1 = "Lahore Punjab Pakistan";
			addressLine1.sendKeys(updatedAddressLine1);

			// Address Line 2
			WebElement addressLine2 = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("address-line-2"))
					);
			addressLine2.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedAddressLine2 = "Lahore Punjab Pakistan 2";
			addressLine2.sendKeys(updatedAddressLine2);

			// City
			WebElement city = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("city"))
					);
			city.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedCity = "Lahore Edit";
			city.sendKeys(updatedCity);

			// ================= SELECT COUNTRY =================
			WebElement countryDP = wait.until(
					ExpectedConditions.elementToBeClickable(By.id("details.country-select-rw"))
					);
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollIntoView({block:'center'});", countryDP
					);
			countryDP.click();

			// Select Country option
			WebElement selectCountry = wait.until(
					ExpectedConditions.presenceOfElementLocated(By.id("option-13"))
					);
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollIntoView({block:'center'});", selectCountry
					);
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", selectCountry);

			// WAIT until dropdown value updates
			wait.until(ExpectedConditions.not(
					ExpectedConditions.textToBe(By.id("details.country-select-rw"), "")
					));

			// Store expected country from dropdown display
			updatedCountry = driver.findElement(
					By.id("details.country-select-rw")
					).getText().trim();

			System.out.println("Expected Country Selected: " + updatedCountry);

			// State
			WebElement state = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("region-state"))
					);
			state.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedState = "Punjab Edit";
			state.sendKeys(updatedState);

			// Post Code
			WebElement postCode = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("postcode"))
					);
			postCode.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedPostCode = "123456";
			postCode.sendKeys(updatedPostCode);

			// Email
			WebElement email = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("email"))
					);
			email.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedEmail = "admin@otofulfilment.com";
			email.sendKeys(updatedEmail);

			// Contact Number
			WebElement contactNumber = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("contact-number"))
					);
			contactNumber.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedContactNumber = "+923076235676";
			contactNumber.sendKeys(updatedContactNumber);

			// Save
			WebElement saveBtn = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.xpath("//button[normalize-space()='Update']")
							)
					);
			saveBtn.click();

			// Verify success message
			// Wait until success message text appears
			By successLocator = By.xpath("//div[contains(text(),'Location updated successfully')]");

			// Wait until text is present in element
			wait.until(ExpectedConditions.textToBePresentInElementLocated(
					successLocator, "Location updated successfully"
					));

			// Now fetch the element
			WebElement successMsg = wait.until(
					ExpectedConditions.visibilityOfElementLocated(successLocator)
					);

			String successText = successMsg.getText().trim();
			String expectedMsg = "Location updated successfully";

			// Assertion
			Assert.assertEquals(successText, expectedMsg,
					"Success message mismatch! Expected: " + expectedMsg + " but Found: " + successText);

			// Print success message
			System.out.println("Location updated successfully. Message displayed: " + successText);

			// Switch back to main window
			driver.switchTo().window(mainWindowHandle);
			Thread.sleep(3000);

			// ================= VERIFY EDITED VALUES =================
			System.out.println("Finding edited location in table to reopen edit form");

			// Scroll left to return table to starting position
			System.out.println("Scrolling left to reset table position");

			WebElement tableContainerAgainLeft = driver.findElement(
					By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]")
					);

			// Scroll fully to the left
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollLeft = 0;", tableContainerAgainLeft
					);

			Thread.sleep(1000);

			// Retry mechanism to handle table refresh delays
			int retries = 5;
			WebElement editedLocationCell = null;
			String editedRowIndex = null;

			for (int attempt = 0; attempt < retries; attempt++) {
				try {
					// Wait until the edited location cell is present
					editedLocationCell = wait.until(ExpectedConditions.presenceOfElementLocated(
							By.xpath("//div[@role='gridcell' and @data-field='name' and contains(normalize-space(text()), '" + updatedLocationName + "')]")
							));

					// Get the row containing this location
					WebElement editedRow = editedLocationCell.findElement(By.xpath("./ancestor::div[@role='row']"));
					editedRowIndex = editedRow.getAttribute("data-rowindex");

					if (editedRowIndex != null) {
						System.out.println("Edited location found at row index: " + editedRowIndex);
						break; // Exit retry loop if found
					}
				} catch (Exception e) {
					System.out.println("Attempt " + (attempt + 1) + " failed, retrying after 2 seconds...");
					Thread.sleep(2000); // Wait before retrying
				}
			}

			if (editedRowIndex == null) {
				throw new RuntimeException("Edited location not found in table after multiple attempts!");
			}

			// Scroll right to reveal Edit icon
			System.out.println("Scrolling right to reveal Edit icon for reopening");
			WebElement tableContainerAgainRight = driver.findElement(By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]"));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth", tableContainerAgainRight);
			Thread.sleep(1000);

			// Click Edit icon using JS to avoid interception issues
			System.out.println("Clicking Edit icon to reopen form");
			WebElement editIconAgain = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("edit-row-" + editedRowIndex + "-button")
					));
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", editIconAgain
					);

			System.out.println("Edit form reopened successfully for location: " + updatedLocationName);



			// Switch to popup window again
			String mainWindowHandle2 = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle2)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// Fetch values from input fields after reopening the Edit form
			// Location Name
			WebElement locatioNameField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("location-name"))
					);
			String actualLocationName = locatioNameField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", locatioNameField);

			// Contact Name
			WebElement contactNameField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("contact-name"))
					);
			String actualContactName = contactNameField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", contactNameField);

			// Address Line 1
			WebElement addressLine1Field = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("address-line-1"))
					);
			String actualAddressLine1 = addressLine1Field.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addressLine1Field);

			// Address Line 2
			WebElement addressLine2Field = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("address-line-2"))
					);
			String actualAddressLine2 = addressLine2Field.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addressLine2Field);

			// City
			WebElement cityField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("city"))
					);
			String actualCity = cityField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", cityField);

			// Country DP
			WebElement countryDropdown = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("details.country-select-rw"))
					);
			String actualCountry = countryDropdown.getText().trim();
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", countryDropdown);

			// State
			WebElement stateField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("region-state"))
					);
			String actualState = stateField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", stateField);

			// Postcode
			WebElement postcodeField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("postcode"))
					);
			String actualPostCode = postcodeField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", postcodeField);

			// Email
			WebElement emailField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("email"))
					);
			String actualEmail = emailField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", emailField);

			// Contact Number
			WebElement contactNumberField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("contact-number"))
					);
			String actualContactNumber = contactNumberField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", contactNumberField);

			// Step 5: Print and Verify with assertions
			System.out.println("---- Verifying Updated Values ----");
			System.out.println("Expected Location Name: " + updatedLocationName + " | Actual: " + actualLocationName);
			System.out.println("Expected Contact Name: " + updatedContactName + " | Actual: " + actualContactName);
			System.out.println("Expected Address Line 1: " + updatedAddressLine1 + " | Actual: " + actualAddressLine1);
			System.out.println("Expected Address Line 2: " + updatedAddressLine2 + " | Actual: " + actualAddressLine2);
			System.out.println("Expected City: " + updatedCity + " | Actual: " + actualCity);
			System.out.println("Expected Country: " + updatedCountry + " | Actual: " + actualCountry);
			System.out.println("Expected State: " + updatedState + " | Actual: " + actualState);
			System.out.println("Expected Post Code: " + updatedPostCode + " | Actual: " + actualPostCode);
			System.out.println("Expected Email: " + updatedEmail + " | Actual: " + actualEmail);
			System.out.println("Expected Contact Number: " + updatedContactNumber + " | Actual: " + actualContactNumber);


			// Compare with stored values
			System.out.println("---- Verifying All Saved Values ----");
			Assert.assertEquals(actualLocationName, updatedLocationName, "Location Name mismatch!");
			Assert.assertEquals(actualContactName, updatedContactName, "Contact Name mismatch!");
			Assert.assertEquals(actualAddressLine1, updatedAddressLine1, "Address Line 1 mismatch!");
			Assert.assertEquals(actualAddressLine2, updatedAddressLine2, "Address Line 2 mismatch!");
			Assert.assertEquals(actualCity, updatedCity, "City mismatch!");
			Assert.assertEquals(actualCountry, updatedCountry, "Country mismatch!");
			Assert.assertEquals(actualState, updatedState, "State mismatch!");
			Assert.assertEquals(actualPostCode, updatedPostCode, "Postcode mismatch!");
			Assert.assertEquals(actualEmail, updatedEmail, "Email mismatch!");
			Assert.assertEquals(actualContactNumber, updatedContactNumber, "Contact Number mismatch!");

			System.out.println("All updated Location values verified successfully!");

			return updatedLocationName;


		} catch (Exception e) {
			System.err.println("❌ Error during Location edit: " + e.getMessage());
			throw e;
		}
	}

	@Test(priority = 0)
	public void editLocationTest() throws Exception {
		// Execute the edit location flow and log the updated name
		String updatedName = editLocation();
		System.out.println("Updated Location name is: " + updatedName);
	}
}
