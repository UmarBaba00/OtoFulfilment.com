package Marketplace;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import Utility.BaseTest;
import java.util.Random;

public class EditConfig extends BaseTest {

	// ✅ Class level variables to store entered values
	String latestMarketplaceName;
	int randomMaxListed;
	int randomStockBuffer;
	String randomEndDate;
	String randomSyncDate;

	@Test(priority = 0)
	public void editMarketplace() throws Exception {
		util.login();
		util.NavigateToMarketplaceTab();
		
		Thread.sleep(2000);

		System.out.println("Clicking on Edit button against the selected Marketplace");
		WebElement editBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
				By.xpath("(//button[contains(@class, 'MuiButtonBase-root') and @aria-label='edit'])[2]")));

		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", editBtn);
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", editBtn);

		String mainWindowHandle = driver.getWindowHandle();
		for (String handle : driver.getWindowHandles()) {
			if (!handle.equals(mainWindowHandle)) {
				driver.switchTo().window(handle);
				break;
			}
		}

		// ✅ Store values for later verification
		Random random = new Random();
		randomMaxListed = random.nextInt(500) + 1;
		randomStockBuffer = random.nextInt(50) + 1;
		randomEndDate = String.format("%02d/%02d/2025", random.nextInt(12) + 1, random.nextInt(28) + 1);
		randomSyncDate = String.format("%02d/%02d/2025", random.nextInt(12) + 1, random.nextInt(28) + 1);

		System.out.println("Entering Values in Name Input Field");
		Thread.sleep(2000);
		WebElement nameInputfield = wait.until(ExpectedConditions.elementToBeClickable(By.id("name")));

		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nameInputfield);
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", nameInputfield);

		String existingName = nameInputfield.getAttribute("value");

		String baseName = existingName.contains("_") ?
				existingName.substring(0, existingName.indexOf("_")) : existingName;

		latestMarketplaceName = baseName + "_" + (int)(Math.random() * 1000);

		nameInputfield.sendKeys(Keys.CONTROL, "a", Keys.BACK_SPACE);
		nameInputfield.sendKeys(latestMarketplaceName);

		System.out.println("Updated Marketplace Name: " + latestMarketplaceName);

		// Max Listed
		WebElement maxListedInputfield = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("maxListed")));
		maxListedInputfield.click();
		maxListedInputfield.sendKeys(Keys.CONTROL, "a", Keys.BACK_SPACE);
		maxListedInputfield.sendKeys(String.valueOf(randomMaxListed));

		// Stock Buffer
		WebElement stockBufferInputfield = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("stockBuffer")));
		stockBufferInputfield.click();
		stockBufferInputfield.sendKeys(Keys.CONTROL, "a", Keys.BACK_SPACE);
		stockBufferInputfield.sendKeys(String.valueOf(randomStockBuffer));

		// Inventory End Date
		WebElement dateField = wait.until(ExpectedConditions.elementToBeClickable(By.id("sections-inventory-endWhen")));
		dateField.click();
		dateField.sendKeys(Keys.CONTROL, "a", Keys.BACK_SPACE);
		dateField.sendKeys(randomEndDate);

		// Inventory Sync Date
		WebElement inventorySyncDateField = wait.until(ExpectedConditions.elementToBeClickable(By.id("sections-inventory-inventorySyncDate")));
		inventorySyncDateField.click();
		inventorySyncDateField.sendKeys(Keys.CONTROL, "a", Keys.BACK_SPACE);
		inventorySyncDateField.sendKeys(randomSyncDate);

		// Save & Close
		WebElement saveAndCloseButton = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath("//button[contains(@class, 'MuiButtonBase-root') and @type='submit' and contains(., 'Save And Close')]")
				));
		saveAndCloseButton.click();

		System.out.println("✅ Values entered and saved successfully!");
	}

	@Test(priority = 1)
	public void verifyEditConfigUpdatedValues() throws Exception {
		    // Step 1: Highlight the marketplace row (2nd row in the grid)
		    WebElement secondRow = wait.until(ExpectedConditions.presenceOfElementLocated(
		            By.xpath("(//div[@data-field='name']/ancestor::div[contains(@class,'MuiDataGrid-row')])[3]")));

		    ((JavascriptExecutor) driver).executeScript(
		            "arguments[0].style.border='3px solid red'; arguments[0].style.backgroundColor='yellow';",
		            secondRow);

		    System.out.println("Second marketplace row highlighted successfully.");

		    // Step 2: Click Edit button inside this row
		    Thread.sleep(2000);
		    System.out.println("Clicking on Edit button against the selected Marketplace");
		    WebElement editBtn = secondRow.findElement(
		            By.xpath(".//button[starts-with(@id,'integration-edit-button-')]"));

		    wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();

		    // Step 3: Wait for the Edit Form (Modal) to appear
		    WebElement nameInputfield = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("name")));
		    System.out.println("Edit form modal opened successfully.");

		    // Step 4: Read values from input fields
		    String actualName = nameInputfield.getAttribute("value");

		    WebElement maxListedInputfield = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("maxListed")));
		    String actualMaxListed = maxListedInputfield.getAttribute("value");

		    WebElement stockBufferInputfield = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("stockBuffer")));
		    String actualStockBuffer = stockBufferInputfield.getAttribute("value");

		    WebElement dateField = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("sections-inventory-endWhen")));
		    String actualEndDate = dateField.getAttribute("value");

		    WebElement inventorySyncDateField = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("sections-inventory-inventorySyncDate")));
		    String actualSyncDate = inventorySyncDateField.getAttribute("value");

		    // Step 5: Print and Verify with assertions
		    System.out.println("---- Verifying Updated Values ----");
		    System.out.println("Expected Marketplace Name: " + latestMarketplaceName + " | Actual: " + actualName);
		    System.out.println("Expected Max Listed: " + randomMaxListed + " | Actual: " + actualMaxListed);
		    System.out.println("Expected Stock Buffer: " + randomStockBuffer + " | Actual: " + actualStockBuffer);
		    System.out.println("Expected Inventory End Date: " + randomEndDate + " | Actual: " + actualEndDate);
		    System.out.println("Expected Inventory Sync Date: " + randomSyncDate + " | Actual: " + actualSyncDate);

		    Assert.assertEquals(actualName, latestMarketplaceName, "Marketplace Name mismatch!");
		    Assert.assertEquals(actualMaxListed, String.valueOf(randomMaxListed), "Max Listed mismatch!");
		    Assert.assertEquals(actualStockBuffer, String.valueOf(randomStockBuffer), "Stock Buffer mismatch!");
		    Assert.assertEquals(actualEndDate, randomEndDate, "Inventory End Date mismatch!");
		    Assert.assertEquals(actualSyncDate, randomSyncDate, "Inventory Sync Date mismatch!");

		    System.out.println("✅ All updated values verified successfully!");
		}

}
