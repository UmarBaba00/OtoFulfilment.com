package Location;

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

public class AddBin extends BaseTest{

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToLocationTab();
		
		wait = new WebDriverWait(driver, Duration.ofSeconds(120));

	}

	
	public String addBin() throws Exception {

		String randomBinName = null;

		try {
			
			// Call the helper method directly
			EditLocation editLocationHelper = new EditLocation();
			editLocationHelper.driver = this.driver; // share the same driver
			editLocationHelper.wait = this.wait;
			editLocationHelper.util = this.util;

			// Get the newly updated location (throws on failure)
			String updatedName = editLocationHelper.editLocation();
			System.out.println("The updated location name is: " + updatedName); 
			
			Thread.sleep(2000);

			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Navigating to Bin Management section");

			WebElement binManagementSection = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.xpath("//h6[normalize-space()='Bin Management']")
							)
					);
			((JavascriptExecutor) driver).executeScript(
					"arguments[0].scrollIntoView({block:'center'});", binManagementSection
					);

			// Click on Create Bin Btn
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Clicking on Create Bin button");
			WebElement createBinBtn = wait.until(
					ExpectedConditions.elementToBeClickable(By.id("create-bin-button"))
					);
			createBinBtn.click();

			// Generate random bin name
			randomBinName = "Test-" + String.format("%05d", new Random().nextInt(100000));
			System.out.println("Generated Bin Name: " + randomBinName);

			// Bin Name
			WebElement binName = wait.until(
					ExpectedConditions.visibilityOfElementLocated(By.id("create-bin-name"))
					);
			binName.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			binName.sendKeys(randomBinName);
			System.out.println("Random bin entered: " + randomBinName);

			// Search Product Using SKU
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Searching Product Using SKU...");

			WebElement searchProduct = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("product-search-input")
					));
			searchProduct.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			searchProduct.sendKeys("SKU-");

			// Click First ADD Button
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking Add Button");
			WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("product-search-button-add")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addBtn);
			Thread.sleep(500);
			addBtn.click();

			Thread.sleep(2000);

			// Click on Create Bin Btn
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Clicking on Create button");
			WebElement createBtn = wait.until(
					ExpectedConditions.elementToBeClickable(By.id("create-bin-submit"))
					);
			createBtn.click();

			// Verify success message
			// Wait until success message text appears
			By successLocator = By.xpath("//div[contains(text(),'Bin created successfully')]");
			wait.until(ExpectedConditions.textToBePresentInElementLocated(
					successLocator, "Bin created successfully"
					));

			WebElement successMsg = wait.until(
					ExpectedConditions.visibilityOfElementLocated(successLocator)
					);

			String successText = successMsg.getText().trim();
			String expectedMsg = "Bin created successfully";

			Assert.assertEquals(successText, expectedMsg,
					"Success message mismatch! Expected: " + expectedMsg + " but Found: " + successText);

			// Print success message
			System.out.println("Bin created successfully. Message displayed: " + successText);
			
			// Search newly created Bin
			WebElement searchBin = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("bin-search-input")
					));
			searchBin.sendKeys(Keys.CONTROL + "a", Keys.DELETE);
			searchBin.sendKeys(randomBinName);
			
			return randomBinName;

		} catch (Exception e) {
			System.err.println("Error during addBin: " + e.getMessage());
			Assert.fail("Error during addBin: " + e.getMessage(), e);
		}
		return randomBinName;
	}
	
	@Test(priority = 0)
	public void getBin() throws Exception {
		String binName = addBin();
		System.out.println("Newly created bin name is: " + binName);
	}
}
