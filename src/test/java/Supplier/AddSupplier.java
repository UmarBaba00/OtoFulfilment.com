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

public class AddSupplier extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToSupplierTab();
	}

	public String addSupplier() throws Exception {

		int randomNum = (int) (Math.random() * 900) + 100; // 100–999
		String supplierNameValue = "Testing Supplier " + randomNum;


		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// 1. Clicking on Add Supplier Button
			System.out.println("Clicking on Add Supplier Button");
			WebElement addsupplierBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("add-supplier-button")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addsupplierBtn);
			Thread.sleep(500);
			addsupplierBtn.click();

			Thread.sleep(2000);

			// Handle popup window
			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}


			// 2. Enter Supplier Details
			// 2.1 Enter Supplier Name
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Supplier Name");
			WebElement supplierName = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("supplier-name")
					));
			supplierName.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			supplierName.sendKeys(supplierNameValue);

			// 2.2 Enter Name
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Name");
			WebElement name = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-name")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", name);
			name.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			name.sendKeys("QA Tester");

			// 2.3 Enter Company Name
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Company Name");
			WebElement companyName = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-company")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", companyName);
			companyName.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			companyName.sendKeys("Oto Fulfilment");

			// 2.4 Enter Address Line 1
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Address Line 1");
			WebElement addressLine1 = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-line-1")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addressLine1);
			addressLine1.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			addressLine1.sendKeys("Lahore Punjab, Pakistan");

			// 2.5 Enter Address Line 2
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Address Line 2");
			WebElement addressLine2 = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-line-2")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addressLine2);
			addressLine2.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			addressLine2.sendKeys("Gujranwala Punjab, Pakistan");

			// 2.6 Enter City
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering City");
			WebElement city = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-city")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", city);
			city.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			city.sendKeys("Gujranwala Punjab, Pakistan");

			// 2.7 Enter State
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Region/State");
			WebElement state = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-region")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", state);
			state.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			state.sendKeys("Punjab, Pakistan");

			// 2.8 Enter Postcode
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Postcode");
			WebElement postcode = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-postcode")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", postcode);
			postcode.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			postcode.sendKeys("123456");

			// 2.9 Select Country
			System.out.println("Select Country Dropdown");
			WebElement countryDP = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("address.country-select-rw")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", countryDP);
			countryDP.click();

			System.out.println("Selecting Country");
			WebElement selectCountry = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("option-10")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", selectCountry);
			Thread.sleep(500);
			selectCountry.click();

			// 2.10 Enter Email
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Email");
			WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-email")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", email);
			email.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			email.sendKeys("testing123@gmail.com");

			// 2.11 Enter Contact Number
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Contact Number");
			WebElement contactNumber = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("address-contact-number")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", contactNumber);
			contactNumber.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			contactNumber.sendKeys("+923076235676");

			// 3 Search Product Using SKU
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Searching Product Using SKU...");

			WebElement searchProduct = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("product-search-input")
					));
			searchProduct.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			searchProduct.sendKeys("SKU-");

			// 3.1 Click First ADD Button
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking Add Button");
			WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("product-search-button-add")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addBtn);
			Thread.sleep(500);
			addBtn.click();

			Thread.sleep(2000);

			// Handle popup window
			String mainWindowHandle1 = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle1)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// 3.2 Generate Supplier SKU (8 characters)
			String randomSupplierSKU = "SP-SKU" + java.util.UUID.randomUUID().toString().substring(0, 8);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));

			System.out.println("Entering Supplier SKU: " + randomSupplierSKU);

			WebElement supplierSKU = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("supplier-sku-input")
					));
			supplierSKU.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			supplierSKU.sendKeys(randomSupplierSKU);

			// 3.2 Enter Barcode
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Barcode");
			WebElement barcode= wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("supplier-barcode-input")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", barcode);
			barcode.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			barcode.sendKeys("123456");

			// 3.3 Enter Pack Size
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Pack Size");
			WebElement packSize= wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("pack-size-input")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", packSize);
			packSize.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			packSize.sendKeys("10");

			// 3.4 Enter Lead Time (days)
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Lead Time (days)");
			WebElement leadTime= wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("lead-time-input")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", leadTime);
			leadTime.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			leadTime.sendKeys("5");

			// 3.5 Enter Price
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Price");
			WebElement price = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("price-input")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", price);
			price.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			price.sendKeys("50");

			// 3.6 Click Save Button
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking Save Button");
			WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("product-edit-save-button")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", saveBtn);
			Thread.sleep(500);
			saveBtn.click();

			// 4 Click Create Supplier Button
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking Create Supplier Button");
			WebElement createSupplierBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("add-supplier-button-submit")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", createSupplierBtn);
			Thread.sleep(500);
			createSupplierBtn.click();

			// Verify success message
			WebElement successMsg = wait.until(
					ExpectedConditions.presenceOfElementLocated(
							By.xpath("//div[contains(text(),'Supplier created successfully')]")));

			String actualMsg = successMsg.getText().trim();
			String expectedMsg = "Supplier created successfully";

			Assert.assertEquals(actualMsg, expectedMsg, "Success message mismatch!");

			System.out.println("Supplier created successfully. Message displayed: " + actualMsg);

			// ================= FIND & HIGHLIGHT SUPPLIER =================

			driver.switchTo().window(mainWindowHandle);

			// Wait for grid
			wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("//div[contains(@class,'MuiDataGrid-root')]")));

			// Extra delay for React rendering
			Thread.sleep(5000);

			// Scrollable container
			WebElement virtualScroller = driver.findElement(
					By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]"));

			boolean supplierFound = false;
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

						((JavascriptExecutor) driver).executeScript(
								"arguments[0].style.backgroundColor='yellow';" +
										"arguments[0].style.border='3px solid red';", supplier);

						System.out.println("Highlighted supplier: " + supplierNameValue);
						supplierFound = true;
						break;
					}

					lastSeenText = supplierText;
				}

				if (supplierFound) {
					break;
				}

				// Scroll down
				((JavascriptExecutor) driver).executeScript(
						"arguments[0].scrollTop += arguments[0].offsetHeight;", virtualScroller);

				Thread.sleep(1500);

				// Stop when no new suppliers load
				List<WebElement> newSuppliers = driver.findElements(
						By.xpath("//p[starts-with(@id,'supplier-') and substring(@id, string-length(@id) - string-length('-name') + 1) = '-name']"));

				if (!newSuppliers.isEmpty()) {
					String newLastText = newSuppliers.get(newSuppliers.size() - 1).getText().trim();
					if (newLastText.equals(lastSeenText)) {
						System.out.println("Reached end of supplier list.");
						break;
					}
				} else {
					System.out.println("No suppliers found after scroll.");
					break;
				}
			}

			Assert.assertTrue(supplierFound, "Newly added supplier not found in supplier table!");

		} catch (Exception e) {
			System.err.println("Error during supplier creation: " + e.getMessage());
		}
		return supplierNameValue;
	}

	@Test(priority = 0)
	public void addSupplier1() throws Exception {
		addSupplier();
	}
}
