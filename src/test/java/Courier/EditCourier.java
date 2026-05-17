package Courier;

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

public class EditCourier extends BaseTest {


	// ✅ Class-level variables to store updated values
	String updatedCourierName;
	String updatedName;
	String updatedAddressLine1;
	String updatedAddressLine2;
	String updatedAddressLine3;
	String updatedCompanyName;
	String updatedState;
	String updatedCity;
	String updatedCountryCode;
	String updatedPostalCode;
	String updatedEmail;
	String updatedPhoneNumber;

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToCourierTab();
	}

	@Test(priority = 0)
	public void editCourier() throws Exception {

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// 1. Fetch Courier Name from the first row
			System.out.println("Fetching Courier from first row");
			WebElement courierNameElement = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("(//div[@role='gridcell' and @data-field='name' and @data-colindex='1'])[1]")
					));
			String courierNameToEdit = courierNameElement.getText().trim();
			System.out.println("Courier to edit: " + courierNameToEdit);

			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			// 2. Scroll horizontally to make delete icon visible
			System.out.println("Scrolling right to reveal Edit icon");
			WebElement tableContainer = driver.findElement(By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]"));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth", tableContainer);

			// 3. Click on Edit Icon against the selected row
			System.out.println("Clicking on Edit Icon for first Courier: ");
			WebElement editIcon = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("integration-edit-button-0")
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

			// Generate random Courier Name
			updatedCourierName = "Courier-" + String.format("%05d", new Random().nextInt(100000));
			System.out.println("Generated SKU: " + updatedCourierName);
			//
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Entering SKU");

			WebElement courierName = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("name")
					));

			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", courierName);
			courierName.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			courierName.sendKeys(updatedCourierName);
			System.out.println("Courier Name entered: " + updatedCourierName);

			Thread.sleep(2000);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Name");
			WebElement name = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipfrom-name")
					));
			name.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedName = "Hamza Ijaz";
			name.sendKeys(updatedName);


			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Address Line 1");
			WebElement addressLine1 = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipfrom-address1")
					));
			addressLine1.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedAddressLine1 = "Lahore, Punjab Pakistan";
			addressLine1.sendKeys(updatedAddressLine1);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Address Line 2");
			WebElement addressLine2 = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipfrom-address2")
					));
			addressLine2.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedAddressLine2 = "ABCD";
			addressLine2.sendKeys(updatedAddressLine2);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Address Line 3");
			WebElement addressLine3 = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipfrom-address3")
					));
			addressLine3.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedAddressLine3 = "EFGH";
			addressLine3.sendKeys(updatedAddressLine3);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Company Name");
			WebElement companyName = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipfrom-company")
					));
			companyName.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedCompanyName = "Testing Company";
			companyName.sendKeys(updatedCompanyName);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering State/Region");
			WebElement state = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipfrom-state")
					));
			state.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedState = "Lahore, Punjab Pakistan";
			state.sendKeys(updatedState);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering City");
			WebElement city = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipfrom-city")
					));
			city.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedCity = "Lahore";
			city.sendKeys(updatedCity);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking on Country Code Dropdown");
			WebElement countryCodeDP = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("sections.shipFromAddress.countryCode-select-rw")
					));
			countryCodeDP.click();

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Selecting Country Code");
			WebElement selectCountryCode = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("option-5")
					));
			selectCountryCode.click();
			updatedCountryCode = selectCountryCode.getText();

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Postal Code");
			WebElement postalCode = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipfrom-postal")
					));
			postalCode.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedPostalCode = "12345";
			postalCode.sendKeys(updatedPostalCode);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Email");
			WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipfrom-email")
					));
			email.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedEmail = "testing@gmail.com";
			email.sendKeys(updatedEmail);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Phone Numbaer");
			WebElement phoneNumber = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipfrom-phone")
					));
			phoneNumber.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedPhoneNumber = "123456789";
			phoneNumber.sendKeys(updatedPhoneNumber);


			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking on Save Button");
			WebElement saveAndCloseBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("courier-config-save-close-btn")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", saveAndCloseBtn);
			saveAndCloseBtn.click();
			

			// Switch back to the main window
			driver.switchTo().window(mainWindowHandle);
			Thread.sleep(3000);

			System.out.println("Scrolling table to the left side");
			WebElement tableContainer2 = driver.findElement(By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]"));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = 0;", tableContainer2);

			// 1. Fetch Updated Courier Name from the first row
			System.out.println("Fetching Courier from first row");
			WebElement updatedCourierNameElement = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("(//div[@role='gridcell' and @data-field='name' and @data-colindex='1'])[1]")
					));
			String updatedCourierNameToEdit = updatedCourierNameElement.getText().trim();
			System.out.println("Courier to edit: " + updatedCourierNameToEdit);

			//Open Edit Form Again
			// Scroll right and click Edit again
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Scrolling right to reveal Edit icon");
			WebElement tableContainer3 = driver.findElement(By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]"));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth", tableContainer3);

			Thread.sleep(6000); // or better: wait for table refresh

			
			// 3. Click on Edit Icon against the selected row
			System.out.println("Clicking on Edit Icon for first Courier: ");
			WebElement clickEditIconAgain = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("integration-edit-button-0")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", editIcon);
			wait.until(ExpectedConditions.elementToBeClickable(clickEditIconAgain)).click();


			// Switch to popup window again
			String mainWindowHandle2 = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle2)) {
					driver.switchTo().window(handle);
					break;
				}
			}
			
			Thread.sleep(6000); // or better: wait for table refresh


			// ✅ Fetch values from input fields after reopening the Edit form
			// Courier Name
			WebElement courierNameField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("name"))
					);
			String actualCourierName = courierNameField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", courierNameField);

			// Name
			WebElement nameField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipfrom-name"))
					);
			String actualName = nameField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nameField);

			// Address Line 1
			WebElement addressLine1Field = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipfrom-address1"))
					);
			String actualAddressLine1 = addressLine1Field.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addressLine1Field);

			// Address Line 2
			WebElement addressLine2Field = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipfrom-address2"))
					);
			String actualAddressLine2 = addressLine2Field.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addressLine2Field);

			// Address Line 3
			WebElement addressLine3Field = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipfrom-address3"))
					);
			String actualAddressLine3 = addressLine3Field.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addressLine3Field);

			// Company Name
			WebElement companyNameField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipfrom-company"))
					);
			String actualCompanyName = companyNameField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", companyNameField);

			// State/Region
			WebElement stateField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipfrom-state"))
					);
			String actualState = stateField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", stateField);

			// City
			WebElement cityField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipfrom-city"))
					);
			String actualCity = cityField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", cityField);

			// Country Code DP
			WebElement countryCodeDropdown = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("sections.shipFromAddress.countryCode-select-rw"))
					);
			String actualCountryCodeValue = countryCodeDropdown.getText().trim();
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", countryCodeDropdown);

			// Postal Code
			WebElement postalCodeField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipfrom-postal"))
					);
			String actualPostalCode = postalCodeField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", postalCodeField);

			// Email
			WebElement emailField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipfrom-email"))
					);
			String actualEmail = emailField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", emailField);

			// Phone Number
			WebElement phoneNumberField = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipfrom-phone"))
					);
			String actualPhoneNumber = phoneNumberField.getAttribute("value");
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", phoneNumberField);

			

			// Step 5: Print and Verify with assertions
			System.out.println("---- Verifying Updated Values ----");
			System.out.println("Expected Courier Name: " + updatedCourierName + " | Actual: " + actualCourierName);
			System.out.println("Expected Name: " + updatedName + " | Actual: " + actualName);
			System.out.println("Expected Address Line 1: " + updatedAddressLine1 + " | Actual: " + actualAddressLine1);
			System.out.println("Expected Address Line 2: " + updatedAddressLine2 + " | Actual: " + actualAddressLine2);
			System.out.println("Expected Address Line 3: " + updatedAddressLine3 + " | Actual: " + actualAddressLine3);
			System.out.println("Expected Company Name: " + updatedCompanyName + " | Actual: " + actualCompanyName);
			System.out.println("Expected State/Region: " + updatedState + " | Actual: " + actualState);
			System.out.println("Expected City: " + updatedCity + " | Actual: " + actualCity);
			System.out.println("Expected Country Code: " + updatedCountryCode + " | Actual: " + actualCountryCodeValue);
			System.out.println("Expected Postal Code: " + updatedPostalCode + " | Actual: " + actualPostalCode);
			System.out.println("Expected Email: " + updatedEmail + " | Actual: " + actualEmail);
			System.out.println("Expected Phone Number: " + updatedPhoneNumber + " | Actual: " + actualPhoneNumber);

			// ✅ Compare with stored values
			System.out.println("---- Verifying All Saved Values ----");
			Assert.assertEquals(actualCourierName, updatedCourierName, "Courier Name mismatch!");
			Assert.assertEquals(actualName, updatedName, "Name mismatch!");
			Assert.assertEquals(actualAddressLine1, updatedAddressLine1, "Address Line 1 mismatch!");
			Assert.assertEquals(actualAddressLine2, updatedAddressLine2, "Address Line 2 mismatch!");
			Assert.assertEquals(actualAddressLine3, updatedAddressLine3, "Address Line 3 mismatch!");
			Assert.assertEquals(actualCompanyName, updatedCompanyName, "Company Name mismatch!");
			Assert.assertEquals(actualState, updatedState, "State/Region mismatch!");
			Assert.assertEquals(actualCity, updatedCity, "City mismatch!");
			Assert.assertEquals(actualCountryCodeValue, updatedCountryCode, "Country Code mismatch!");
			Assert.assertEquals(actualPostalCode, updatedPostalCode, "Postal Code mismatch!");
			Assert.assertEquals(actualEmail, updatedEmail, "Email mismatch!");
			Assert.assertEquals(actualPhoneNumber, updatedPhoneNumber, "Phone Number mismatch!");

			System.out.println("✅ All updated Courier values verified successfully!");


		} catch (Exception e) {
			System.err.println("Error during Courier edit: " + e.getMessage());
		}
	}

}
