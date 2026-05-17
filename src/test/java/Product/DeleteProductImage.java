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

public class DeleteProductImage extends BaseTest {

	JavascriptExecutor js;

	@BeforeMethod
	public void preSteps() throws Exception {

		util.login();

		wait = new WebDriverWait(driver, Duration.ofSeconds(120));

		// Initialize JavascriptExecutor
		js = (JavascriptExecutor) driver;

		util.NavigateToInventoryTab();

		// Call AddProductImage as pre-request
		AddProductImage imageHelper = new AddProductImage();
		imageHelper.driver = this.driver;
		imageHelper.wait = this.wait;
		imageHelper.util = this.util;
		imageHelper.js = (JavascriptExecutor) this.driver;

		boolean isUploaded = imageHelper.uploadAndShiftProductImages();

		if (!isUploaded) {
			Assert.fail("Image upload failed. Test aborted.");
		}
	}

	// ========================= TEST CASE 1: Delete Single Image ====================== //

	@Test(priority = 1)
	public void deleteSingleImage() {

		try {

			// Click delete icon on first image card
			WebElement deleteIcon = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.id("product-image-delete-0")
							)
					);

			deleteIcon.click();
			System.out.println("Clicked on single image delete icon");

			// ================= SAVE =================
			WebElement saveBtn = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.id("product-images-save-btn")
							)
					);

			js.executeScript("arguments[0].scrollIntoView(true);", saveBtn);
			saveBtn.click();

			// Verify success message
			WebElement successMsg = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.xpath("//div[contains(text(),'Images updated successfully')]")
							)
					);

			Assert.assertTrue(successMsg.isDisplayed(),
					"Images updated successfully");

			System.out.println("Single image deleted successfully");

			// ================= Close =================
			WebElement closeBtn = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.id("product-images-close-btn")
							)
					);

			js.executeScript("arguments[0].scrollIntoView(true);", closeBtn);
			closeBtn.click();

		} catch (Exception e) {
			Assert.fail("Single image delete test failed: " + e.getMessage());
		}
	}

	// ====================== TEST CASE 2: Delete Multiple Images================== //

	@Test(priority = 2)
	public void deleteMultipleImages() {

		try {

			// Click delete mode button
			WebElement deleteBtn = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.id("product-images-delete-mode")
							)
					);

			deleteBtn.click();
			System.out.println("Clicked on Delete button");

			// Locate all image cards instead of images
			java.util.List<WebElement> images = wait.until(
					ExpectedConditions.presenceOfAllElementsLocatedBy(
							By.xpath("//img[contains(@alt,'Product image')]/ancestor::div[contains(@class,'MuiCard-root')]")
							)
					);

			System.out.println("Total Images Found: " + images.size());

			// Select all images
			for (WebElement imgCard : images) {

				js.executeScript("arguments[0].scrollIntoView({block:'center'});", imgCard);

				Thread.sleep(500);

				// JS click to avoid interception
				js.executeScript("arguments[0].click();", imgCard);

				System.out.println("Selected Image");
			}

			System.out.println("All images selected");

			// Click delete again
			WebElement deleteBtnagain = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.id("product-images-delete-confirm")
							)
					);

			deleteBtnagain.click();

			// Confirm delete popup
			WebElement confirmDeleteBtn = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.id("delete-integration-button-submit")
							)
					);

			confirmDeleteBtn.click();
			System.out.println("Confirmed multiple image delete");

			// ================= SAVE =================
			WebElement saveBtn = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.id("product-images-save-btn")
							)
					);

			js.executeScript("arguments[0].scrollIntoView(true);", saveBtn);
			saveBtn.click();

			// Verify success message
			WebElement successMsg = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.xpath("//div[contains(text(),'Images updated successfully')]")
							)
					);

			Assert.assertTrue(successMsg.isDisplayed(),
					"Images updated successfully");

			System.out.println("Multiple images deleted successfully");

			// ================= Close =================
			WebElement closeBtn = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.id("product-images-close-btn")
							)
					);

			js.executeScript("arguments[0].scrollIntoView(true);", closeBtn);
			closeBtn.click();

		} catch (Exception e) {
			Assert.fail("Multiple image delete test failed: " + e.getMessage());
		}
	}
}