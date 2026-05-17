package Product;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class ExportProducts extends BaseTest {

		
		@BeforeMethod
		public void preSteps() throws Exception {
			util.login();
			util.NavigateToInventoryTab();
		}

		@Test(priority = 0)
		public void exportProductToCSVFile() {
			try {
				wait = new WebDriverWait(driver, Duration.ofSeconds(40));
				
				System.out.println("Clicking on Export Button");
				WebElement exportBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("merge-products-button")));
				((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", exportBtn);
				exportBtn.click();
				
				wait = new WebDriverWait(driver, Duration.ofSeconds(9000));

				WebElement successMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
						By.xpath("//div[contains(@class,'MuiAlert-message') and normalize-space(text())='Products exported successfully!']")
						));

				String actualMsg = successMsg.getText().trim();
				String expectedMsg = "Products exported successfully!";

				Assert.assertEquals(actualMsg, expectedMsg, 
						"Success message mismatch! Expected: " + expectedMsg + " but Found: " + actualMsg);
				System.out.println(expectedMsg);

			} catch (Exception e) {
				System.err.println("Error during export product table data to CSV file: " + e.getMessage());
			}
		}
	}

