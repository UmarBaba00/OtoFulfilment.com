package Product;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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

public class AddProductImage extends BaseTest {

	JavascriptExecutor js;

	@BeforeMethod
	public void preSteps() throws Exception {

		util.login();

		// ✅ Initialize once
		wait = new WebDriverWait(driver, Duration.ofSeconds(120));
		js = (JavascriptExecutor) driver;

		util.NavigateToInventoryTab();
	}

	public boolean uploadAndShiftProductImages() {

		try {

			// Ensure objects are initialized when used as helper
			if (js == null) {
				js = (JavascriptExecutor) driver;
			}

			if (wait == null) {
				wait = new WebDriverWait(driver, Duration.ofSeconds(120));
			}

			// ================= WAIT FOR PAGE LOAD =================
			wait.until(webDriver ->
			((JavascriptExecutor) webDriver)
			.executeScript("return document.readyState")
			.equals("complete")
					);

			// ================= RESET SCROLL =================
			WebElement tableContainer = wait.until(
					ExpectedConditions.presenceOfElementLocated(
							By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]")
							)
					);

			js.executeScript("arguments[0].scrollTop = 0;", tableContainer);

			// Horizontal scroll
			js.executeScript("arguments[0].scrollLeft = arguments[0].scrollWidth;", tableContainer);

			// ================= CLICK IMAGE ICON =================
			Thread.sleep(2000);
			WebElement imageIcon = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.id("images-row-0-button")
							)
					);

			js.executeScript("arguments[0].scrollIntoView({block:'center', inline:'center'});", imageIcon);
			js.executeScript("arguments[0].click();", imageIcon);

			// ================= HANDLE POPUP WINDOW =================
			Thread.sleep(2000);

			wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.id("product-images-modal")
					));

			WebElement addImageBtn = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.id("product-images-add-btn")
							)
					);

			addImageBtn.click();

			// ================= LOAD IMAGES =================
			Thread.sleep(2000);

			String projectDir = System.getProperty("user.dir");

			Path imagePath1 = Paths.get(projectDir, "src", "test", "resources", "test-images", "images.jfif");
			Path imagePath2 = Paths.get(projectDir, "src", "test", "resources", "test-images", "Stone.PNG");

			if (!Files.exists(imagePath1) || !Files.exists(imagePath2)) {
				System.err.println("Image files not found.");
				return false;
			}

			WebElement fileInput = wait.until(
					ExpectedConditions.presenceOfElementLocated(
							By.xpath("//input[@type='file']")
							)
					);

			fileInput.sendKeys(
					imagePath1.toAbsolutePath().toString() + "\n" +
							imagePath2.toAbsolutePath().toString()
					);

			// ================= SHIFT FIRST IMAGE =================
			Thread.sleep(2000);

			WebElement shiftArrowIcon = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.id("product-image-move-right-0")
							)
					);

			js.executeScript("arguments[0].scrollIntoView(true);", shiftArrowIcon);
			shiftArrowIcon.click();

			System.out.println("Shifted first image.");

			// ================= SAVE =================
			WebElement saveBtn = wait.until(
					ExpectedConditions.elementToBeClickable(
							By.id("product-images-save-btn")
							)
					);

			js.executeScript("arguments[0].scrollIntoView(true);", saveBtn);
			saveBtn.click();

			// ================= VERIFY SUCCESS =================
			WebElement successMsg2 = wait.until(
					ExpectedConditions.visibilityOfElementLocated(
							By.xpath("//div[contains(text(),'Images updated successfully')]")
							)
					);

			String successText = successMsg2.getText().trim();

			if (successText.equals("Images updated successfully")) {
				System.out.println("Images updated successfully.");
				return true;
			}

			return false;

		} catch (Exception e) {

			System.err.println("Error during product image upload: " + e.getMessage());
			Assert.fail("Error during product image upload", e);
			return false;
		}
	}

	@Test(priority = 0)
	public void uploadImages() {
		uploadAndShiftProductImages();
	}
}