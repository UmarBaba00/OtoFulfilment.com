package Order;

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

public class EditOrder extends BaseTest {

	// ✅ Class level variables to store entered values
	String updatedQuantity;
	String updatedMarketplace; 
	String updatedIntegration;
	//    String updatedReferenceNumber;
	String updatedReference;
	String updatedShipName;
	String updatedShipCompany;
	String updatedAddress1;
	String updatedAddress2;
	String updatedCity;
	String updatedRegion;
	String updatedPostcode;
	String updatedCountry;
	String updatedEmail;
	String updatedContact;

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.navigateToOrdersTab();
	}

	public String editOrder() throws Exception {

		String orderNumber2 = null; // declare outside try so it can be returned

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// ✅ Call the helper method directly
			AddOrder addOrderHelper = new AddOrder();
			addOrderHelper.driver = this.driver; // share the same driver
			addOrderHelper.wait = this.wait;
			addOrderHelper.util = this.util;

			// ✅ Get the newly added order
			String orderNumber = addOrderHelper.addOrder();
			System.out.println("The Order Number is: " + orderNumber); 

			// If no Order was returned → click cancel and fail the test
			if (orderNumber == null) {
				System.out.println("No order found. Canceling Edit form...");
				Assert.fail("No enabled order found. Test aborted after canceling the edit form.");
				return null; // stop execution
			}


			Thread.sleep(6000);

			// Refresh Orders Table
			WebElement refreshDataGrid = wait.until(ExpectedConditions.elementToBeClickable(By.id("datagrid-button-refresh")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", refreshDataGrid);
			Thread.sleep(1000);
			refreshDataGrid.click();

			Thread.sleep(6000);

			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// Find all rows in the order table
			List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
					By.xpath("//div[@role='row' and @data-rowindex]")
					));

			boolean foundPending = false;

			for (WebElement row : rows) {
				String rowIndex = row.getAttribute("data-rowindex");

				// Get Order Number in this row
				WebElement orderNumber1 = row.findElement(By.xpath(".//div[@role='gridcell' and @data-field='orderNumber']"));
				String orderNumberText = orderNumber1.getText().trim();

				// Get Status in this row
				WebElement statusElement = row.findElement(By.xpath(".//div[@role='gridcell' and @data-field='status']//span"));
				String orderStatusText = statusElement.getText().trim();

				System.out.println("Row " + rowIndex + " => Order: " + orderNumberText + " | Status: " + orderStatusText);

				// If status is pending → perform editing
				if (orderStatusText.equalsIgnoreCase("pending")) {
					foundPending = true;
					System.out.println("Found Pending Order: " + orderNumberText);

					// ================= FIX: Reset scroll & safely click Edit =================
					System.out.println("Resetting vertical scroll to top");
					WebElement tableContainer = driver.findElement(
							By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]")
							);
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollTop = 0;", tableContainer);
					Thread.sleep(500);

					System.out.println("Scrolling right to reveal Edit icon");
					((JavascriptExecutor) driver).executeScript(
							"arguments[0].scrollLeft = arguments[0].scrollWidth;", tableContainer);
					Thread.sleep(500);

					System.out.println("Locating Edit Icon");
					WebElement editIcon = wait.until(ExpectedConditions.presenceOfElementLocated(
							By.id("edit-row-" + rowIndex + "-button")
							));

					// Scroll to CENTER of viewport (avoids header overlap)
					((JavascriptExecutor) driver).executeScript(
							"arguments[0].scrollIntoView({block:'center', inline:'center'});",
							editIcon
							);
					Thread.sleep(500);

					// Safe JS click (MUI recommended)
					System.out.println("Clicking on Edit Icon using JS");
					((JavascriptExecutor) driver).executeScript("arguments[0].click();", editIcon);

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

					// 5. Enter Product Quantity
					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Entering Product Quantity");
					WebElement productQuantity = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.id("order-item-quantity-0")
							));
					productQuantity.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
					updatedQuantity = "10";
					productQuantity.sendKeys(updatedQuantity);

					// 6. Add General Infprmation
					System.out.println("Select Marketplace Dropdown");
					WebElement marketplaceDP = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("marketplace-select-rw")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", marketplaceDP);
					marketplaceDP.click();

					System.out.println("Selecting Marketplace");
					WebElement selectMarketplace = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("option-1")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", selectMarketplace);
					Thread.sleep(500);
					selectMarketplace.click();
					updatedMarketplace = selectMarketplace.getText();

					System.out.println("Select Integration Name Dropdown");
					WebElement integrationNameDP = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("integrationName-select-rw")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", integrationNameDP);
					integrationNameDP.click();

					System.out.println("Selecting Integration Name");
					WebElement integrationName = wait.until(ExpectedConditions.elementToBeClickable(
							By.xpath("//*[starts-with(@id,'option-1')]")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", integrationName);
					Thread.sleep(500);
					integrationName.click();
					updatedIntegration = integrationName.getText();


					Thread.sleep(2000);
					// Generate random external reference (8 characters)
					String randomReference = "REF-" + java.util.UUID.randomUUID().toString().substring(0, 8);

					// Assign randomReference → updatedReference
					updatedReference = randomReference;

					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Entering External Reference: " + updatedReference);
					WebElement externalReference = wait.until(
							ExpectedConditions.visibilityOfElementLocated(By.id("external-reference"))
							);
					externalReference.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
					externalReference.sendKeys(updatedReference);

					// 7. Add Customer Info
					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Entering Shipping Name");
					WebElement shippingName = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.id("shipping-name")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", shippingName);
					shippingName.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
					updatedShipName = "Testing Shipping";
					shippingName.sendKeys(updatedShipName);

					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Entering Shipping Company");
					WebElement shippingCompany = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.id("shipping-company")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", shippingCompany);
					shippingCompany.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
					updatedShipCompany = "Testing Shipping Company";
					shippingCompany.sendKeys(updatedShipCompany);

					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Entering Address Line 1");
					WebElement addressLine1 = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.id("shipping-address-line-1")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addressLine1);
					addressLine1.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
					updatedAddress1 = "Lahore Punjab Pakistan";
					addressLine1.sendKeys(updatedAddress1);

					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Entering Address Line 2");
					WebElement addressLine2 = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.id("shipping-address-line-2")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addressLine2);
					addressLine2.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
					updatedAddress2 = "ABCD";
					addressLine2.sendKeys(updatedAddress2);

					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Entering City");
					WebElement city = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.id("shipping-city")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", city);
					city.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
					updatedCity = "Lahore";
					city.sendKeys(updatedCity);

					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Entering Region/State");
					WebElement region = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.id("shipping-region")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", region);
					region.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
					updatedRegion = "Punjab";
					region.sendKeys(updatedRegion);

					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Entering Postcode");
					WebElement postcode = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.id("shipping-postcode")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", postcode);
					postcode.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
					updatedPostcode = "12345";
					postcode.sendKeys(updatedPostcode);

					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Select Country Dropdown");
					WebElement countryDP = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("customer.shippingAddress.country-select-rw")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", countryDP);
					countryDP.click();

					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Selecting Country");
					WebElement country = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("option-9")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", country);
					Thread.sleep(500);
					country.click();
					updatedCountry = country.getText();

					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Entering Email");
					WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.id("shipping-email")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", email);
					email.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
					updatedEmail = "test@gmail.com";
					email.sendKeys(updatedEmail);

					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Entering Contact Number");
					WebElement contactNumber = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.id("shipping-contact-number")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", contactNumber);
					contactNumber.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
					updatedContact = "123456789";
					contactNumber.sendKeys(updatedContact);


					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Clicking on Update Order Button");
					WebElement updateOrderBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("id-edit-order-submit")));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", updateOrderBtn);
					updateOrderBtn.click();


					// Verify success message
					WebElement successMsg = wait.until(ExpectedConditions.presenceOfElementLocated(
							By.xpath("//div[contains(@class,'MuiAlert-message')]")
							));
					String successText = successMsg.getText().trim();

					String expectedMsg = "Order updated successfully!";
					Assert.assertEquals(successText, expectedMsg, 
							"Success message mismatch! Expected: " + expectedMsg + " but Found: " + successText);

					// Print success message if assertion passes
					System.out.println("Order updated successfully. Message displayed: " + successText);

					// Switch back to the main window
					driver.switchTo().window(mainWindowHandle);
					Thread.sleep(6000);

					System.out.println("Scrolling table to the left side");
					WebElement tableContainer2 = driver.findElement(By.xpath("//div[contains(@class, 'MuiDataGrid-virtualScroller')]"));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollLeft = 0;", tableContainer2);

					// Wait for the table to update after order updated
					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					WebElement firstOrderCell = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.xpath("//div[@role='gridcell' and @data-field='orderNumber'][1]")
							));
					orderNumber2 = firstOrderCell.getText();
					System.out.println("Newly Edit Order Number: " + orderNumber2);

					// Verify Created Order in the Table
					wait = new WebDriverWait(driver, Duration.ofSeconds(60));
					System.out.println("Search Edit Order");
					WebElement searchOrder = wait.until(ExpectedConditions.visibilityOfElementLocated(
							By.name("search")
							));
					searchOrder.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
					searchOrder.sendKeys(orderNumber2);
					searchOrder.sendKeys(Keys.ENTER);


					break; // Stop loop after first pending order
				}
			}

			if (!foundPending) {
				String errorMsg = "No pending order found in the table.";
				System.err.println(errorMsg);
				Assert.fail(errorMsg); // Fail the test if no pending order
			}

			// Always re-locate table after update
			WebElement tableContainer = wait.until(
					ExpectedConditions.presenceOfElementLocated(
							By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]")
							)
					);

			// Reset scroll (important after re-render)
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollTop = 0;", tableContainer);
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollLeft = arguments[0].scrollWidth;", tableContainer);
			Thread.sleep(500);

			// Re-locate Edit icon (DO NOT reuse old reference)
			WebElement editIconAgain = wait.until(
					ExpectedConditions.presenceOfElementLocated(
							By.id("edit-row-0-button")
							)
					);

			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollIntoView({block:'center'});",
					editIconAgain
					);
			Thread.sleep(500);

			((JavascriptExecutor) driver).executeScript("arguments[0].click();", editIconAgain);

			System.out.println("Edit form opened again successfully");

			// Switch to popup window again
			String mainWindowHandle2 = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle2)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// Fetch values from input fields after reopening the Edit form
			// Quantity
			String actualQuantity = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("order-item-quantity-0"))
					).getAttribute("value");

			// Marketplace (dropdown)
			WebElement marketplaceDropdown = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("marketplace-select-rw"))
					);
			String actualMarketplace = marketplaceDropdown.getText().trim();

			// Integration Name (dropdown)
			WebElement integrationDropdown = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("integrationName-select-rw"))
					);
			String actualIntegration = integrationDropdown.getText().trim();

			//			// Reference Number
			//			String actualReferenceNumber = wait.until(
			//					ExpectedConditions.visibilityOfElementLocated(By.id("reference-numbers"))
			//					).getAttribute("value");

			// External Reference
			String actualReference = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("external-reference"))
					).getAttribute("value");

			// Shipping Name
			String actualShipName = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipping-name"))
					).getAttribute("value");

			// Shipping Company
			String actualShipCompany = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipping-company"))
					).getAttribute("value");

			// Address Line 1
			String actualAddress1 = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipping-address-line-1"))
					).getAttribute("value");

			// Address Line 2
			String actualAddress2 = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipping-address-line-2"))
					).getAttribute("value");

			// City
			String actualCity = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipping-city"))
					).getAttribute("value");

			// Region / State
			String actualRegion = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipping-region"))
					).getAttribute("value");

			// Postcode
			String actualPostcode = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipping-postcode"))
					).getAttribute("value");

			// Country (dropdown)
			WebElement countryDropdown = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("customer.shippingAddress.country-select-rw"))
					);
			String actualCountry = countryDropdown.getText().trim();

			// Email
			String actualEmail = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipping-email"))
					).getAttribute("value");

			// Contact Number
			String actualContact = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("shipping-contact-number"))
					).getAttribute("value");

			// Step 5: Print and Verify with assertions
			System.out.println("---- Verifying Updated Values ----");
			System.out.println("Expected Product Quantity: " + updatedQuantity + " | Actual: " + actualQuantity);
			System.out.println("Expected Marketplace Name: " + updatedMarketplace + " | Actual: " + actualMarketplace);
			System.out.println("Expected Integration Name: " + updatedIntegration + " | Actual: " + actualIntegration);
			//		    System.out.println("Expected Reference Number: " + updatedReferenceNumber + " | Actual: " + actualReferenceNumber);
			System.out.println("Expected Reference: " + updatedReference + " | Actual: " + actualReference);
			System.out.println("Expected Shipping Name: " + updatedShipName + " | Actual: " + actualShipName);
			System.out.println("Expected Shipping Company: " + updatedShipCompany + " | Actual: " + actualShipCompany);
			System.out.println("Expected Address Line 1: " + updatedAddress1 + " | Actual: " + actualAddress1);
			System.out.println("Expected Address Line 2: " + updatedAddress2 + " | Actual: " + actualAddress2);
			System.out.println("Expected City: " + updatedCity + " | Actual: " + actualCity);
			System.out.println("Expected Region/State: " + updatedRegion + " | Actual: " + actualRegion);
			System.out.println("Expected Postcode: " + updatedPostcode + " | Actual: " + actualPostcode);
			System.out.println("Expected Country: " + updatedCountry + " | Actual: " + actualCountry);
			System.out.println("Expected Email: " + updatedEmail + " | Actual: " + actualEmail);
			System.out.println("Expected Contact: " + updatedContact + " | Actual: " + actualContact);

			// ✅ Compare with stored values
			System.out.println("---- Verifying All Saved Values ----");
			Assert.assertEquals(actualQuantity, updatedQuantity, "Quantity mismatch!");
			Assert.assertEquals(actualMarketplace, updatedMarketplace, "Marketplace mismatch!");
			Assert.assertEquals(actualIntegration, updatedIntegration, "Integration mismatch!");
			// Assert.assertEquals(actualReferenceNumber, updatedReferenceNumber, "Reference Number mismatch!");
			Assert.assertEquals(actualReference, updatedReference, "Reference mismatch!");
			Assert.assertEquals(actualShipName, updatedShipName, "Shipping Name mismatch!");
			Assert.assertEquals(actualShipCompany, updatedShipCompany, "Shipping Company mismatch!");
			Assert.assertEquals(actualAddress1, updatedAddress1, "Address Line 1 mismatch!");
			Assert.assertEquals(actualAddress2, updatedAddress2, "Address Line 2 mismatch!");
			Assert.assertEquals(actualCity, updatedCity, "City mismatch!");
			Assert.assertEquals(actualRegion, updatedRegion, "Region mismatch!");
			Assert.assertEquals(actualPostcode, updatedPostcode, "Postcode mismatch!");
			Assert.assertEquals(actualCountry, updatedCountry, "Country mismatch!");
			Assert.assertEquals(actualEmail, updatedEmail, "Email mismatch!");
			Assert.assertEquals(actualContact, updatedContact, "Contact Number mismatch!");

			System.out.println("✅ All updated order values verified successfully!");

			wait = new WebDriverWait(driver, Duration.ofSeconds(6000));
			System.out.println("Clicking on Cancel Order Button");
			WebElement cancelOrderBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("edit-order-cancel")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", cancelOrderBtn);
			cancelOrderBtn.click();


		} catch (Exception e) {
			System.err.println("Error during edit order: " + e.getMessage());
		}

		return orderNumber2;
	}

	@Test(priority = 0)
	public void editOrder1() throws Exception {
		editOrder();
	}
}
