package Product;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class SearchProduct extends BaseTest {
	
	@BeforeMethod
    public void preSteps() throws Exception {
		util.login();
		util.NavigateToInventoryTab();
    }
	
	@Test(priority = 0)
	public void searchSKU() throws Exception {
	    
	    try {
	        wait = new WebDriverWait(driver, Duration.ofSeconds(40));
	        
	     // 1. Fetch sku from the first row
	    	System.out.println("Fetching Product from first row");
	    	WebElement skuElement = wait.until(ExpectedConditions.presenceOfElementLocated(
	    	    By.xpath("(//div[@role='gridcell' and @data-field='sku' and @data-colindex='0'])[1]")
	    	));
	    	String skuText = skuElement.getText().trim();
	    	System.out.println("SKU to edit: " + skuText);
	        
	    	wait = new WebDriverWait(driver, Duration.ofSeconds(40));
	        System.out.println("Clicking on Filter Dropdown");
	        WebElement filterDP = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//button[normalize-space(.)='Filters']")));
	        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", filterDP);
	        filterDP.click();

	       
	        wait = new WebDriverWait(driver, Duration.ofSeconds(40));
	        System.out.println("Entering SKU");
	        WebElement skuSearch = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("sku")));
	        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", skuSearch);
	        skuSearch.sendKeys(skuText);
	       
	        Thread.sleep(3000);
	        WebElement resultRow = wait.until(ExpectedConditions.presenceOfElementLocated(
	        		By.xpath("//div[contains(normalize-space(.),'" + skuText + "')]")));
	        		
	        ((JavascriptExecutor) driver).executeScript(
	                "arguments[0].style.border='3px solid red'; arguments[0].style.background='yellow';", resultRow);

	        System.out.println("Highlighted the searched SKU row.");

	    } catch (Exception e) {
	        System.err.println("Error during integration: " + e.getMessage());
	    }
	}

}
