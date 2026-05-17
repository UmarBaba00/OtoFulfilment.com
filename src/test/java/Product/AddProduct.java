package Product;

import Utility.BaseTest;

import java.time.Duration;
import java.util.Random;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class AddProduct extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToInventoryTab();
	}

	@Test
	public void addProduct() throws Exception {

		wait = new WebDriverWait(driver, Duration.ofSeconds(40));

		// 1. Selecting Location from Locations Dropdown
		System.out.println("Waiting for Select Location Dropdown to be clickable...");
		WebElement locationDP = wait.until(ExpectedConditions.presenceOfElementLocated(
				By.id("location-select")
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

		System.out.println("Clicking on Add Button");
		WebElement addBtn = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("add-product-button")));
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addBtn);
		addBtn.click();
		Thread.sleep(2000);

		// Switch to popup window
		String mainWindowHandle = driver.getWindowHandle();
		for (String handle : driver.getWindowHandles()) {
			if (!handle.equals(mainWindowHandle)) {
				driver.switchTo().window(handle);
				break;
			}
		}

		// Generate SKU
		String randomSku = "SKU-" + String.format("%05d", new Random().nextInt(100000));
		System.out.println("Generated SKU: " + randomSku);

		WebElement sku = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("sku")));
		sku.sendKeys(randomSku);
		Thread.sleep(1000);

		WebElement productName = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("name")));
		productName.sendKeys("Testing Product 2");
		Thread.sleep(1000);

		WebElement barcode = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("barcode")));
		barcode.sendKeys("12345678");
		Thread.sleep(1000);

		WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("add-product-button-submit")));
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", saveBtn);
		saveBtn.click();
		System.out.println("✅ Product added successfully");
	}
}
