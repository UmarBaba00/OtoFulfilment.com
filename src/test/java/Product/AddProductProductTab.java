package Product;

import java.time.Duration;
import java.util.Random;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class AddProductProductTab extends BaseTest {
	
	@BeforeMethod
    public void preSteps() throws Exception {
		util.login();
		util.NavigateToInventoryTab();
    }

	
	@Test(priority = 0)
	public void addProduct() throws Exception {

	    try {
	    	// Wait until the page is fully loaded
	    	new WebDriverWait(driver, Duration.ofSeconds(40)).until(
	    	    webDriver -> ((JavascriptExecutor) webDriver).executeScript("return document.readyState").equals("complete")
	    	);
	        System.out.println("Clicking on Add Button");
	        WebElement addBtn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//button[normalize-space(text())='Add Product']")));
	        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addBtn);
	        addBtn.click();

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
	        String randomSku = "SKU-" + String.format("%05d", new Random().nextInt(100000));
	        System.out.println("Generated SKU: " + randomSku);
//
	        wait = new WebDriverWait(driver, Duration.ofSeconds(40));
	        System.out.println("Entering SKU");
	        
	        WebElement sku = wait.until(ExpectedConditions.visibilityOfElementLocated(
	        	    By.id("sku")
	        	));

	        	((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", sku);
	        	sku.click();
	        	sku.clear();
	        	sku.sendKeys(randomSku);

	        	System.out.println("SKU entered: " + randomSku);

	        Thread.sleep(2000);

	        wait = new WebDriverWait(driver, Duration.ofSeconds(40));
	        System.out.println("Entering Product Name");
	        WebElement productName = wait.until(ExpectedConditions.visibilityOfElementLocated(
	        		By.id("name")
	        		));
	        productName.sendKeys("Testing Product 2");

	        Thread.sleep(2000);

	        wait = new WebDriverWait(driver, Duration.ofSeconds(40));
	        System.out.println("Entering Barcode");
	        WebElement barcode = wait.until(ExpectedConditions.visibilityOfElementLocated(
	        		By.id("barcode")
	        		));
	        barcode.sendKeys("123456");

	        Thread.sleep(2000);

	        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
	        System.out.println("Clicking on Save Button");
	        WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@type='submit' and normalize-space()='Save']")));
	        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", saveBtn);
	        saveBtn.click();

	        // Switch back to the main window
	        driver.switchTo().window(mainWindowHandle);
	        Thread.sleep(3000);

	        System.out.println("Verifying the newly added SKU in Product Table");
	        WebElement searchInput = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("search")));
	        searchInput.clear();
	        searchInput.sendKeys(randomSku);
	        searchInput.sendKeys(Keys.ENTER);

	        Thread.sleep(2000);

	        // Verify if the SKU is present in the product table
	        WebElement skuInTable = wait.until(ExpectedConditions.presenceOfElementLocated
	        		(By.xpath("//div[@role='gridcell' and @data-field='sku' and contains(text(),'" + randomSku + "')]")
	        		));
	        if (skuInTable.isDisplayed()) {
	            System.out.println("SKU found in the Product Table: " + randomSku);
	        } else {
	            System.err.println("SKU NOT found in the Product Table: " + randomSku);
	        }

	    } catch (Exception e) {
	        System.err.println("Error during integration: " + e.getMessage());
	    }
	}

}
