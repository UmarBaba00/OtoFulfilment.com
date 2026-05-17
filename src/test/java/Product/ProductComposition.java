package Product;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class ProductComposition extends BaseTest {
	
	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToInventoryTab();
	}


	 @Test(priority = 0)
	    public void productComposition() {

	        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(40));

	        try {

	            // 1. Fetch SKU from product list (main page)
	            WebElement skuElement = wait.until(
	                    ExpectedConditions.presenceOfElementLocated(
	                            By.xpath("(//div[@role='gridcell' and @data-field='sku'])[1]"))
	            );

	            String skuToEdit = skuElement.getText().trim();
	            System.out.println("SKU to edit: " + skuToEdit);

	            // 2. Scroll horizontally
	            WebElement tableContainer = driver.findElement(
	                    By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]"));

	            ((JavascriptExecutor) driver).executeScript(
	                    "arguments[0].scrollLeft = arguments[0].scrollWidth", tableContainer);

	            // 3. Click Composition icon
	            WebElement compositionIcon = wait.until(
	                    ExpectedConditions.elementToBeClickable(
	                            By.xpath("//button[contains(@id,'composition-row')]")));
	            compositionIcon.click();

	            // 4. Switch window if popup opens
	            String mainWindow = driver.getWindowHandle();
	            for (String handle : driver.getWindowHandles()) {
	                if (!handle.equals(mainWindow)) {
	                    driver.switchTo().window(handle);
	                    break;
	                }
	            }

	            // 5. Click Add SKU
	            WebElement addSkuBtn = wait.until(
	                    ExpectedConditions.elementToBeClickable(By.id("composition-add-btn")));
	            addSkuBtn.click();

	            // 6. Search product
	            WebElement searchBar = wait.until(
	                    ExpectedConditions.visibilityOfElementLocated(
	                            By.id("product-search-input")));

	            searchBar.clear();
	            searchBar.sendKeys("SKU_");

	            // 7. WAIT FOR TABLE BODY (CRITICAL FIX)
	            WebElement tableBody = wait.until(
	                    ExpectedConditions.presenceOfElementLocated(
	                            By.xpath("//table[contains(@class,'MuiTable-root')]//tbody"))
	            );

	            // 8. VALIDATE SEARCH RESULTS (ROWS)
	            List<WebElement> resultRows = tableBody.findElements(By.tagName("tr"));

	            if (resultRows.isEmpty()) {
	                Assert.fail("Test Failed: No products found after searching with 'SKU_'");
	            }

	            System.out.println("Products found after search: " + resultRows.size());

	            // 9. Enter quantity for first two rows
	            for (int i = 0; i < Math.min(2, resultRows.size()); i++) {

	                WebElement qtyInput = resultRows.get(i).findElement(
	                        By.xpath(".//input"));

	                qtyInput.clear();
	                qtyInput.sendKeys("10");
	            }

	            // 10. Click Add button
	            WebElement addButton = wait.until(
	                    ExpectedConditions.elementToBeClickable(
	                            By.id("product-search-add-btn")));
	            addButton.click();

	            // 11. Click Save button
	            WebElement saveButton = wait.until(
	                    ExpectedConditions.elementToBeClickable(
	                            By.id("composition-save-btn")));
	            saveButton.click();

	            System.out.println("Product composition completed successfully.");

	        } catch (Exception e) {
	            Assert.fail("Test Failed due to exception: " + e.getMessage());
	        }
	    }
}

