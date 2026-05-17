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

public class AddOrder extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.navigateToOrdersTab();
	}

	public String addOrder() throws Exception {

		String orderNumber = null;
		String oldOrderNumber = null;

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			/* ================= Capture existing top order ================= */
			System.out.println("Capturing existing top order number...");
			WebElement existingFirstOrder = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.xpath("(//div[@role='gridcell' and @data-field='orderNumber'])[1]")
							));
			oldOrderNumber = existingFirstOrder.getText();
			System.out.println("Existing Order Number: " + oldOrderNumber);

			// 1. Selecting Location from Locations Dropdown
			System.out.println("Waiting for Select Location Dropdown to be clickable...");
			WebElement locationDP = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("//div[@role='combobox' and @aria-label='Select location']")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", locationDP);
			Thread.sleep(2000);
			System.out.println("Clicking on Select Location Dropdown...");
			locationDP.click();

			Thread.sleep(2000);
			System.out.println("Selecting Location");
			WebElement selectLocation = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("//li[@role='option' and normalize-space(text())='Test Default']")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", selectLocation);
			Thread.sleep(500);
			selectLocation.click();

			// 2. Clicking on Add New Order Button
			System.out.println("Clicking on Add New Order Button");
			WebElement addNewOrderBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("//button[normalize-space(text())='Add New Order']")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addNewOrderBtn);
			Thread.sleep(500);
			addNewOrderBtn.click();

			Thread.sleep(2000);

			// Handle popup window
			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}


			// 1️ Search Product Using SKU
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
			System.out.println("🔍 Searching Product Using SKU...");

			WebElement searchProduct = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("product-search-input")
					));
			searchProduct.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			searchProduct.sendKeys("SKU-");

			Thread.sleep(2000);

			// 2️ Locate the inner table container for the products
			WebElement tableContainer = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("//div[contains(@class,'MuiPaper-root MuiPaper-elevation MuiPaper-rounded MuiPaper-elevation1 mui-pa5krg')]") // This targets the inner table container
					));

			// Ensure we scroll the inner table container
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollTop = 0;", tableContainer);

			// 3️ Loop for lazy-loaded rows: Scroll through the table until we find a product with qty > 0 or until no more rows can be loaded
			boolean productAdded = false;
			boolean scrollComplete = false;
			long scrollHeightBefore = 0; // Change to 'long'
			long scrollHeightAfter = 0; // Change to 'long'

			while (!scrollComplete && !productAdded) {
				// 3️.1 Get all visible rows from the inner table
				List<WebElement> productRows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
						By.xpath("//table[contains(@class,'MuiTable-root')]//tbody/tr") // This ensures we're grabbing rows in the product table
						));

				System.out.println("Found " + productRows.size() + " rows in product table.");
				for (WebElement row : productRows) {
					// Scroll row into view for visibility
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", row);

					List<WebElement> cells = row.findElements(By.tagName("td"));
					if (cells.size() < 4) continue;

					// Re-read qty safely after scrolling into view
					String qtyText = cells.get(2).getText().trim();
					qtyText = qtyText.replaceAll("[^0-9-]", "");
					if (qtyText.isEmpty()) qtyText = "0";

					// Parse quantity as Long instead of Integer
					Long availableQty = Long.parseLong(qtyText);
					System.out.println("Row: " + row.getText() + " | Qty: " + availableQty);

					if (availableQty > 0) {
						System.out.println("Found product with qty = " + availableQty);

						// Scroll and click Add button
						WebElement addBtn = cells.get(3).findElement(By.xpath(".//button[contains(@id,'product-search-button-add')]"));
						((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addBtn);
						wait.until(ExpectedConditions.elementToBeClickable(addBtn)).click();

						System.out.println("Clicked ADD button successfully");
						productAdded = true;
						break;
					}
				}

				// 3️.2 Handle table scroll inside the inner table container
				scrollHeightBefore = (Long) ((JavascriptExecutor) driver).executeScript("return arguments[0].scrollHeight;", tableContainer); // Ensure it's cast to 'Long'
				((JavascriptExecutor) driver).executeScript("arguments[0].scrollTop += 200;", tableContainer); // Scroll by 200px
				Thread.sleep(500); // brief pause to allow new rows to load
				scrollHeightAfter = (Long) ((JavascriptExecutor) driver).executeScript("return arguments[0].scrollHeight;", tableContainer); // Ensure it's cast to 'Long'

				// Check if scroll has reached bottom and no new rows are loading
				if (scrollHeightBefore == scrollHeightAfter) {
					scrollComplete = true;
				}
			}

			if (!productAdded) {
				Assert.fail("❌ No product found with quantity > 0");
			}


			// 4. Enter Product Quantity
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Product Quantity");
			WebElement productQuantity = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("order-item-quantity-0")
					));
			productQuantity.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			productQuantity.sendKeys("10");

			// 5. Add General Infprmation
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


			Thread.sleep(2000);

			// Generate random external reference (8 characters)
			String randomExternalRef = "REF-" + java.util.UUID.randomUUID().toString().substring(0, 8);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));

			System.out.println("Entering External Reference: " + randomExternalRef);

			WebElement externalReference = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.id("external-reference")));
			externalReference.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			externalReference.sendKeys(randomExternalRef);

			// 6. Add Customer Info
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Shipping Name");
			WebElement shippingName = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipping-name")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", shippingName);
			shippingName.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			shippingName.sendKeys("Testing Shipping");

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Shipping Company");
			WebElement shippingCompany = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipping-company")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", shippingCompany);
			shippingCompany.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			shippingCompany.sendKeys("Testing Shipping Company");

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Address Line 1");
			WebElement addressLine1 = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipping-address-line-1")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addressLine1);
			addressLine1.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			addressLine1.sendKeys("Lahore Punjab Pakistan");

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Address Line 2");
			WebElement addressLine2 = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipping-address-line-2")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addressLine2);
			addressLine2.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			addressLine2.sendKeys("ABCD");

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering City");
			WebElement city = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipping-city")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", city);
			city.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			city.sendKeys("Lahore");

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Region/State");
			WebElement region = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipping-region")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", region);
			region.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			region.sendKeys("Punjab");

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Postcode");
			WebElement postcode = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipping-postcode")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", postcode);
			postcode.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			postcode.sendKeys("12345");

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

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Email");
			WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipping-email")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", email);
			email.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			email.sendKeys("test@gmail.com");

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Contact Number");
			WebElement contactNumber = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("shipping-contact-number")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", contactNumber);
			contactNumber.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			contactNumber.sendKeys("123456789");


			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking on Create Button");
			WebElement createOrderBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("id-add-order-submit")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", createOrderBtn);
			createOrderBtn.click();

			// Switch back to the main window
			driver.switchTo().window(mainWindowHandle);
			Thread.sleep(3000);

			/* ================= Wait for NEW Order ================= */
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			wait.until(ExpectedConditions.not(
					ExpectedConditions.textToBe(
							By.xpath("(//div[@role='gridcell' and @data-field='orderNumber'])[1]"),
							oldOrderNumber)));

			WebElement firstOrderCell = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.xpath("(//div[@role='gridcell' and @data-field='orderNumber'])[1]")));

			orderNumber = firstOrderCell.getText();
			System.out.println("Newly Created Order Number: " + orderNumber);

		} catch (Exception e) {
			System.err.println("Error during order creation: " + e.getMessage());
		}
		return orderNumber;
	}

	@Test(priority = 0)
	public void addOrder1() throws Exception {
		addOrder();
	}
}
