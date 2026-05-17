package Courier;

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

public class DeleteCourier extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToCourierTab();
	}

	@Test(priority = 1)
	public void deleteSelectedMarketplaceRow() throws Exception {
		
		Thread.sleep(6000);

	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(40));

	    // Locator for pagination text
	    By recordTextLocator = By.xpath("//p[contains(@class,'MuiTablePagination-displayedRows')]");

	    // Wait for pagination info to appear
	    WebElement recordTextElement = wait.until(ExpectedConditions.visibilityOfElementLocated(recordTextLocator));
	    String[] parts = recordTextElement.getText().split(" of ");
	    if (parts.length < 2) {
	        throw new Exception("Unable to parse record count from text: " + recordTextElement.getText());
	    }
	    int originalTotalRecords = Integer.parseInt(parts[1].trim());

	    // Locate first row
	    By firstRowLocator = By.xpath("//div[@role='row' and @data-rowindex='0']");
	    WebElement firstRow = wait.until(ExpectedConditions.visibilityOfElementLocated(firstRowLocator));

	    // Highlight for debugging
	    ((JavascriptExecutor) driver).executeScript(
	            "arguments[0].style.border='2px solid red'; arguments[0].style.backgroundColor='lightpink';", firstRow);

	    // Store data for verification
	    String firstRowData = firstRow.getText().trim();
	    System.out.println("Data in the first row before deletion: " + firstRowData);

	    // Click delete icon/button
	    WebElement deleteIcon = firstRow.findElement(By.id("integration-delete-button-0"));
	    deleteIcon.click();
	    System.out.println("Clicked on delete icon.");

	    // Wait for popup delete button and click
	    WebElement popupDeleteButton = wait.until(ExpectedConditions.elementToBeClickable(
	            By.xpath("//button[@type='button' and normalize-space(text())='Delete']")));
	    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", popupDeleteButton);
	    popupDeleteButton.click();
	    System.out.println("Clicked on popup delete button");

	    // Wait for success message
	    By successMessageLocator = By.xpath("//*[contains(text(),'Courier Integration Deleted Successfully')]");
	    WebElement successMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(successMessageLocator));

	    // Assert success message
	    String actualMessage = successMessage.getText().trim();
	    Assert.assertEquals(actualMessage, "Courier Integration Deleted Successfully",
	            "Success message did not match!");
	    System.out.println("Verified success message: " + actualMessage);

	    // Wait a bit to allow table refresh after deletion
	    Thread.sleep(3000);

	    // Re-fetch pagination info
	    recordTextElement = wait.until(ExpectedConditions.visibilityOfElementLocated(recordTextLocator));
	    parts = recordTextElement.getText().split(" of ");
	    if (parts.length < 2) {
	        throw new Exception("Unable to parse updated record count.");
	    }
	    int updatedTotalRecords = Integer.parseInt(parts[1].trim());

	    System.out.println("Original Total Records: " + originalTotalRecords);
	    System.out.println("Updated Total Records: " + updatedTotalRecords);

	    // Assert record count decreased
	    Assert.assertTrue(updatedTotalRecords < originalTotalRecords, "Record was not deleted successfully.");

	    // Verify first row changed
	    WebElement newFirstRow = wait.until(ExpectedConditions.visibilityOfElementLocated(firstRowLocator));
	    String newFirstRowData = newFirstRow.getText().trim();
	    System.out.println("Data in the new first row: " + newFirstRowData);

	    Assert.assertNotEquals(newFirstRowData, firstRowData, "First row data did not change after deletion.");
	}


}
