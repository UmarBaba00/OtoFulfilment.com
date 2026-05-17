package Location;

import java.time.Duration;
import java.util.Random;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class AddProductLocation extends BaseTest {
	
	@BeforeMethod
    public void preSteps() throws Exception {
		util.login();
		util.NavigateToLocationTab();
    }

	@Test(priority = 0)
	public void addLocation() throws Exception {
		try {
			// Wait until the page is fully loaded
			new WebDriverWait(driver, Duration.ofSeconds(40)).until(
					webDriver -> ((JavascriptExecutor) webDriver).executeScript("return document.readyState").equals("complete")
					);
			System.out.println("Clicking on Add Button");
			WebElement addLocationBtn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//button[normalize-space(text())='Add Location']")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addLocationBtn);
			addLocationBtn.click();

			Thread.sleep(9000);

			// Handle popup window
			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			// Generate random SKU
			String randomLocationName = "Lhr-" + String.format("%05d", new Random().nextInt(100000));
			System.out.println("Generated SKU: " + randomLocationName);
			//
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Entering Location Name");

			WebElement lName = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("name")
					));

			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", lName);
			lName.sendKeys(randomLocationName);

			System.out.println("Product Location entered: " + randomLocationName);

			Thread.sleep(2000);

			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Entering Contact Name");
			WebElement productName = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("details-name")
					));
			productName.sendKeys("Hamza Ijaz");


			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Entering Address Line 1");
			WebElement addressLine1 = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("details-firstLine")
					));
			addressLine1.sendKeys("Lahore Punjab Pakistan");

			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Entering Address Line 2");
			WebElement addressLine2 = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("details-secondLine")
					));
			addressLine2.sendKeys("Lahore Punjab Pakistan 2");

			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Entering City");
			WebElement city = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("details-city")
					));
			city.sendKeys("Lahore");

			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Entering Region/State");
			WebElement state = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("details-region")
					));
			state.sendKeys("Punjab");

			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Entering Post Code");
			WebElement postCode = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("details-postcode")
					));
			postCode.sendKeys("12345");

			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Clicking on Country Dropdown");
			WebElement countryDP = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("details.country-select-rw")
					));
			countryDP.click();

			wait = new WebDriverWait(driver, Duration.ofSeconds(40));
			System.out.println("Selecting Country");
			WebElement selectCountry = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("option-12")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", selectCountry);
			Thread.sleep(3000);
			selectCountry.click();

			wait = new WebDriverWait(driver, Duration.ofSeconds(30));
			System.out.println("Clicking on Save Button");
			WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space(text())='Save']")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", saveBtn);
			saveBtn.click();
			
			// Verify success message
            WebElement successMsg = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//div[contains(text(),'Location created successfully')]")
            ));
            String successText = successMsg.getText().trim();

            String expectedMsg = "Location created successfully";
            Assert.assertEquals(successText, expectedMsg, 
                    "Success message mismatch! Expected: " + expectedMsg + " but Found: " + successText);
            
         // Print success message if assertion passes
            System.out.println("Order deleted successfully. Message displayed: " + successText);

			// Switch back to the main window
			driver.switchTo().window(mainWindowHandle);
			Thread.sleep(3000);


			// Verify if the Location is present in the Location table
			WebElement locationInTable = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.xpath("//div[@role='gridcell' and @data-field='name' and @data-colindex='0' and contains(text(),'" + randomLocationName + "')]")
					));

			if (locationInTable.isDisplayed()) {
				System.out.println("Location found in the Product Table: " + randomLocationName);

				// Highlight the row containing the location
				((JavascriptExecutor) driver).executeScript(
						"arguments[0].style.border='2px solid red'; arguments[0].style.backgroundColor='yellow';",
						locationInTable
						);
			} else {
				System.err.println("Location NOT found in the Product Table: " + randomLocationName);
			}


		} catch (Exception e) {
			System.err.println("Error during integration: " + e.getMessage());
		}
	}

}
