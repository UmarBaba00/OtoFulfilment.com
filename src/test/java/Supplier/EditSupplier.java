package Supplier;

import java.time.Duration;
import java.util.List;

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

public class EditSupplier extends BaseTest {

	// ✅ Class level variables to store entered values
	String updatedSupplierName;
	String updatedName; 
	String updatedCompanyName;
	String updatedAddressLine1;
	String updatedAddressLine2;
	String updatedCity;
	String updatedRegion;
	String updatedPostcode;
	String updatedCountry;
	String updatedEmail;
	String updatedContact;
	String updatedSuplierSKU;
	String updatedBarcode;
	String updatedPackSize;
	String updatedLeadTime;
	String updatedPrice;

	WebDriverWait wait;

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToSupplierTab();
	}

	@Test(priority = 1)
	public void editSupplier() throws Exception {

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// ================= CREATE SUPPLIER =================
			AddSupplier addSupplier = new AddSupplier();
			addSupplier.driver = this.driver;
			addSupplier.wait = this.wait;

			String supplierNameValue = addSupplier.addSupplier();
			System.out.println("Supplier created: " + supplierNameValue);

			// ================= FIND SUPPLIER ROW =================
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("//div[contains(@class,'MuiDataGrid-root')]")));

			Thread.sleep(5000); // React render buffer

			WebElement virtualScroller = driver.findElement(
					By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]"));

			boolean supplierFound = false;
			String supplierId = null;
			String lastSeenText = "";

			while (true) {

				List<WebElement> supplierNames = driver.findElements(
						By.xpath("//p[starts-with(@id,'supplier-') and substring(@id, string-length(@id) - string-length('-name') + 1) = '-name']"));

				for (WebElement supplier : supplierNames) {

					String supplierText = supplier.getText().trim();
					System.out.println("Supplier found: " + supplierText);

					if (supplierText.equalsIgnoreCase(supplierNameValue)) {

						((JavascriptExecutor) driver).executeScript(
								"arguments[0].scrollIntoView({block:'center'});", supplier);

						// Extract supplierId from: supplier-19-name
						String supplierElementId = supplier.getAttribute("id");
						supplierId = supplierElementId
								.replace("supplier-", "")
								.replace("-name", "");

						System.out.println("Supplier ID extracted: " + supplierId);

						supplierFound = true;
						break;
					}

					lastSeenText = supplierText;
				}

				if (supplierFound) {
					break;
				}

				((JavascriptExecutor) driver).executeScript(
						"arguments[0].scrollTop += arguments[0].offsetHeight;", virtualScroller);

				Thread.sleep(1500);

				List<WebElement> newSuppliers = driver.findElements(
						By.xpath("//p[starts-with(@id,'supplier-') and substring(@id, string-length(@id) - string-length('-name') + 1) = '-name']"));

				if (!newSuppliers.isEmpty()) {
					String newLastText = newSuppliers.get(newSuppliers.size() - 1).getText().trim();
					if (newLastText.equals(lastSeenText)) {
						break;
					}
				} else {
					break;
				}
			}

			Assert.assertTrue(supplierFound, "Supplier not found in supplier list!");
			Assert.assertNotNull(supplierId, "Supplier ID could not be extracted!");

			// ================= CLICK EDIT ICON =================
			WebElement editButton = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.id("supplier-" + supplierId + "-edit-button")
							)
					);

			editButton.click();
			System.out.println("Clicked Edit icon for supplier ID: " + supplierId);

			// === Now continue with your existing popup handling ===
			Thread.sleep(2000);

			// Switch to popup window
			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// 1 Enter Supplier Name
			int randomNum = (int) (Math.random() * 900) + 100; // 100–999
			updatedSupplierName = "Testing Supplier " + randomNum;

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Supplier Name");
			WebElement supplierName = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("supplier-name")
					));
			supplierName.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			supplierName.sendKeys(updatedSupplierName);

			// 2 Enter Address
			// 2.1 Enter Name
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Name");
			WebElement name = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-name")
					));
			name.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedName = "SQA Engineeer";
			name.sendKeys(updatedName);

			// 2.2 Enter Company Name
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Company Name");
			WebElement companyName = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-company")
					));
			companyName.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedCompanyName = "OtoFulfilment.com";
			companyName.sendKeys(updatedCompanyName);

			// 2.3 Enter Address Line 1
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Address Line 1");
			WebElement addressLine1 = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-line-1")
					));
			addressLine1.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedAddressLine1 = "Gujranwala, Punjab Pakistan.";
			addressLine1.sendKeys(updatedAddressLine1);

			// 2.4 Enter Address Line 2
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Address Line 2");
			WebElement addressLine2 = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-line-2")
					));
			addressLine2.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedAddressLine2 = "Lahore, Punjab Pakistan.";
			addressLine2.sendKeys(updatedAddressLine2);

			// 2.6 Enter City
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering City");
			WebElement city = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-city")
					));
			city.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedCity = "Gujranwala";
			city.sendKeys(updatedCity);

			// 2.7 Enter Region/State
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Region");
			WebElement region = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-region")
					));
			region.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedRegion = "Punjab";
			region.sendKeys(updatedRegion);

			// 2.8 Enter Postcode
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Postcode");
			WebElement postcode = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-postcode")
					));
			postcode.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedPostcode = "98765";
			postcode.sendKeys(updatedPostcode);

			// 2.9 Select Country
			System.out.println("Select Country Dropdown");
			WebElement countryDP = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("address.country-select-rw")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", countryDP);
			countryDP.click();

			System.out.println("Selecting Country");
			WebElement selectCountry = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("option-1")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", selectCountry);
			Thread.sleep(500);
			selectCountry.click();
			updatedCountry = selectCountry.getText();

			// 2.10 Enter Email
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Email");
			WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-email")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", email);
			email.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedEmail = "testing123@gmail.com";
			email.sendKeys(updatedEmail);

			// 2.11 Enter Contact Number
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Contact Number");
			WebElement contactNumber = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-contact-number")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", contactNumber);
			contactNumber.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedContact = "+923471234567";
			contactNumber.sendKeys(updatedContact);

			// 3 Edit Product Details
			// 3.1 Click on edit icon
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking Add Button");
			WebElement editBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("edit-product-0")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", editBtn);
			Thread.sleep(500);
			editBtn.click();

			// === Now continue with your existing popup handling ===
			Thread.sleep(2000);

			// Switch to popup window
			String mainWindowHandle1 = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle1)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// 3.2 Generate Supplier SKU (8 characters)
			String randomSupplierSKU = "SP-SKU" + java.util.UUID.randomUUID().toString().substring(0, 8);

			updatedSuplierSKU = randomSupplierSKU;
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));

			System.out.println("Entering Supplier SKU: " + updatedSuplierSKU);

			WebElement supplierSKU = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("supplier-sku-input")
					));
			supplierSKU.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			supplierSKU.sendKeys(updatedSuplierSKU);

			// 3.2 Enter Barcode
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Barcode");
			WebElement barcode= wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("supplier-barcode-input")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", barcode);
			barcode.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedBarcode = "78910";
			barcode.sendKeys(updatedBarcode);

			// 3.3 Enter Pack Size
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Pack Size");
			WebElement packSize= wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("pack-size-input")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", packSize);
			packSize.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedPackSize = "20";
			packSize.sendKeys(updatedPackSize);

			// 3.4 Enter Lead Time (days)
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Lead Time (days)");
			WebElement leadTime= wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("lead-time-input")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", leadTime);
			leadTime.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedLeadTime = "10";
			leadTime.sendKeys(updatedLeadTime);

			// 3.5 Enter Price
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Price");
			WebElement price = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("price-input")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", price);
			price.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			updatedPrice = "100";
			price.sendKeys(updatedPrice);

			// 3.6 Click Save Button
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking Save Button");
			WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("product-edit-save-button")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", saveBtn);
			Thread.sleep(500);
			saveBtn.click();

			// 4 Click Update Supplier Button
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking Update Supplier Button");
			WebElement updateSupplierBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("edit-supplier-button-submit")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", updateSupplierBtn);
			Thread.sleep(500);
			updateSupplierBtn.click();

			// Verify success message
			WebElement successMsg = wait.until(
					ExpectedConditions.presenceOfElementLocated(
							By.xpath("//div[contains(text(),'Supplier updated successfully')]")));

			String actualMsg = successMsg.getText().trim();
			String expectedMsg = "Supplier updated successfully";

			Assert.assertEquals(actualMsg, expectedMsg, "Success message mismatch!");

			System.out.println("Supplier updated successfully. Message displayed: " + actualMsg);

			// ================= CLICK EDIT ICON AGAIN=================
			WebElement editButtonAgain = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.id("supplier-" + supplierId + "-edit-button")
							)
					);

			editButtonAgain.click();
			System.out.println("Clicked Edit icon for supplier ID: " + supplierId);

			// === Now continue with your existing popup handling ===
			Thread.sleep(2000);

			// Switch to popup window
			String mainWindowHandle2 = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle2)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// ✅ Fetch values from input fields after reopening the Edit form
			// 1 Supplire Name
			String actualSupplierName = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("supplier-name"))
					).getAttribute("value");

			// 2.1 Name
			String actualName = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("address-name"))
					).getAttribute("value");

			// 2.2 Company Name
			String actualCompanyName = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("address-company"))
					).getAttribute("value");

			// 2.3 Addresss Line 1
			String actualAddressLine1 = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("address-line-1"))
					).getAttribute("value");

			// 2.4 Addresss Line 2
			String actualAddressLine2 = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("address-line-2"))
					).getAttribute("value");

			// 2.5 City
			String actualCity = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("address-city"))
					).getAttribute("value");

			// 2.5 Region/State
			String actualRegion = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("address-region"))
					).getAttribute("value");

			// 2.6 Postcode
			String actualPostcode = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("address-postcode"))
					).getAttribute("value");

			// 2.7 Country (dropdown)
			WebElement countryDropdown = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("address.country-select-rw"))
					);
			String actualCountry = countryDropdown.getText().trim();

			// 2.8 Email
			String actualEmail = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("address-email"))
					).getAttribute("value");

			// 2.9 Contact Number
			String actualContact = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("address-contact-number"))
					).getAttribute("value");

			//			// 3 Product Details
			//			// 3.1 Supplier SKU
			//			String actualSupplierSKU = wait.until(
			//					ExpectedConditions.visibilityOfElementLocated(By.id("address-contact-number"))
			//					).getAttribute("value");

			// Step 5: Print and Verify with assertions
			System.out.println("---- Verifying Updated Values ----");
			System.out.println("Expected Supplier Name: " + updatedSupplierName + " | Actual: " + actualSupplierName);
			System.out.println("Expected Name: " + updatedName + " | Actual: " + actualName);
			System.out.println("Expected Company Name: " + updatedCompanyName + " | Actual: " + actualCompanyName);
			System.out.println("Expected Address Line 1: " + updatedAddressLine1 + " | Actual: " + actualAddressLine1);
			System.out.println("Expected Address Line 2: " + updatedAddressLine2 + " | Actual: " + actualAddressLine2);
			System.out.println("Expected City: " + updatedCity + " | Actual: " + actualCity);
			System.out.println("Expected Region/State: " + updatedRegion + " | Actual: " + actualRegion);
			System.out.println("Expected Postcode: " + updatedPostcode + " | Actual: " + actualPostcode);
			System.out.println("Expected Country: " + updatedCountry + " | Actual: " + actualCountry);
			System.out.println("Expected Email: " + updatedEmail + " | Actual: " + actualEmail);
			System.out.println("Expected Contact: " + updatedContact + " | Actual: " + actualContact);

			// ✅ Compare with stored values
			System.out.println("---- Verifying All Saved Values ----");
			Assert.assertEquals(actualSupplierName, updatedSupplierName, "Supplier Name mismatch!");
			Assert.assertEquals(actualName, updatedName, "Name mismatch!");
			Assert.assertEquals(actualCompanyName, updatedCompanyName, "Company mismatch!");
			Assert.assertEquals(actualAddressLine1, updatedAddressLine1, "Address Line 1 mismatch!");
			Assert.assertEquals(actualAddressLine2, updatedAddressLine2, "Address Line 2 mismatch!");
			Assert.assertEquals(actualCity, updatedCity, "City mismatch!");
			Assert.assertEquals(actualRegion, updatedRegion, "Region/State mismatch!");
			Assert.assertEquals(actualPostcode, updatedPostcode, "Postcode mismatch!");
			Assert.assertEquals(actualCountry, updatedCountry, "Country mismatch!");
			Assert.assertEquals(actualEmail, updatedEmail, "Email mismatch!");
			Assert.assertEquals(actualContact, updatedContact, "Contact Number mismatch!");

			System.out.println("✅ All updated order values verified successfully!");

			wait = new WebDriverWait(driver, Duration.ofSeconds(6000));
			System.out.println("Clicking on Cancel Button");
			WebElement cancelBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("edit-supplier-button-cancel")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", cancelBtn);
			cancelBtn.click();


		} catch (Exception e) {
			System.err.println("Error during edit supplier: " + e.getMessage());
		}
	}
}
