package Marketplace;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Random;

import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base32;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import Utility.BaseTest;

import com.eatthepath.otp.TimeBasedOneTimePasswordGenerator;
import java.security.Key;

public class MarketplaceIntegration extends BaseTest {

	private String generatedIntegrationName;

	// ===================MAIN TEST METHOD================ //
	@Test(priority = 0)
	public void marketplaceIntegrationFlow() throws Exception {

		util.login();
		util.NavigateToMarketplaceTab();

		String integrationName = integrateMarketplace();
		enterOtp();
		selectAccount();

		System.out.println("Returned Integration Name: " + integrationName);
		Assert.assertNotNull(integrationName, "Integration Name should not be null");
	}

	// ============STEP 1 - CREATE INTEGRATION============= //
	public String integrateMarketplace() throws Exception {

		wait = new WebDriverWait(driver, Duration.ofSeconds(60));

		WebElement addIntegrationBtn = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath("//button[contains(text(),'Add Integration')]")));
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addIntegrationBtn);
		addIntegrationBtn.click();

		// Handle popup
		String mainWindowHandle = driver.getWindowHandle();
		for (String handle : driver.getWindowHandles()) {
			if (!handle.equals(mainWindowHandle)) {
				driver.switchTo().window(handle);
				break;
			}
		}

		WebElement popupIntegrationButton = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath("//*[@id='modal-body']//button[contains(text(),'Integrate')]")));
		popupIntegrationButton.click();

		driver.switchTo().window(mainWindowHandle);

		Thread.sleep(2000);

		// Generate random name
		generatedIntegrationName = "Auto_" + new Random().nextInt(10000);

		WebElement integrationNameField = wait.until(
				ExpectedConditions.visibilityOfElementLocated(By.id("name")));
		integrationNameField.clear();
		integrationNameField.sendKeys(generatedIntegrationName);

		System.out.println("Integration Name: " + generatedIntegrationName);

		Thread.sleep(3000);

		// Select Marketplace
		WebElement marketplaceDropdown = wait.until(
				ExpectedConditions.elementToBeClickable(By.id("amazonCountry-select-rw")));
		marketplaceDropdown.click();

		WebElement ukOption = wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath("//li[normalize-space()='United Kingdom']")));
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", ukOption);

		// Save
		WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath("//*[@id='modal-body']//form//button")));
		((JavascriptExecutor) driver).executeScript("arguments[0].click();", saveBtn);

		// Click Authorize
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				WebElement authorizeBtn = wait.until(ExpectedConditions.elementToBeClickable(
						By.xpath("//*[@id='modal-body']//button[contains(text(),'Authorize')]")));
				authorizeBtn.click();
				break;
			} catch (StaleElementReferenceException e) {
				Thread.sleep(1000);
			}
		}

		// Enter Email
		WebElement email = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("ap_email")));
		email.sendKeys("admin@otofulfilment.com");
		email.sendKeys(Keys.ENTER);

		// Enter Password
		WebElement password = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("ap_password")));
		password.sendKeys("ZSUmpyGN6vy4db");
		password.sendKeys(Keys.ENTER);

		return generatedIntegrationName;
	}

	// ================STEP 2 - ENTER OTP =============== //
	public void enterOtp() throws Exception {

		boolean otpSubmitted = false;
		int maxRetries = 5;
		int attempts = 0;

		while (!otpSubmitted && attempts < maxRetries) {

			attempts++;

			WebElement otpInputField = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("auth-mfa-otpcode")));

			int otp = generateOtp();
			System.out.println("Attempt " + attempts + " OTP: " + otp);

			otpInputField.clear();
			otpInputField.sendKeys(String.valueOf(otp));

			WebElement authSigninButton = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("auth-signin-button")));
			authSigninButton.click();

			Thread.sleep(3000);

			if (isOtpValid()) {
				otpSubmitted = true;
				System.out.println("OTP Verified Successfully");
			} else {
				System.out.println("Invalid OTP, retrying...");
				Thread.sleep(10000);
			}
		}

		if (!otpSubmitted) {
			throw new RuntimeException("Failed to submit OTP after retries.");
		}
	}

	// ================STEP 3 - SELECT ACCOUNT================ //
	public void selectAccount() throws Exception {

		WebElement ukOption = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath("//button[.//span[text()='United Kingdom']]")));
		ukOption.click();

		WebElement shadowHost = driver.findElement(
				By.cssSelector("kat-button[data-test='confirm-selection']"));

		JavascriptExecutor js = (JavascriptExecutor) driver;
		WebElement selectAccountBtn = (WebElement) js.executeScript(
				"return arguments[0].shadowRoot.querySelector('button')", shadowHost);
		selectAccountBtn.click();

		WebElement checkbox = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath("//*[@id='root']/div/div/div[3]/kat-checkbox/div[1]")));
		checkbox.click();

		WebElement confirmBtn = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath("//*[@id='navigationBar']/kat-button[2]/button")));
		confirmBtn.click();
		
		Thread.sleep(2000);

		WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(
				By.id("amazon-step-three-button-submit")));
		submitBtn.click();

		System.out.println("Marketplace Integration Completed Successfully");
	}

	// ===============OTP GENERATOR============== //
	private int generateOtp() {

		try {
			final TimeBasedOneTimePasswordGenerator totp =
					new TimeBasedOneTimePasswordGenerator();

			Base32 base32 = new Base32();
			final byte[] decodedKey = base32.decode(
					"OIQP BFYV ZECA 3M4F QIUZ VFHO 7VHK IZG7 7H3H 6T2T EVKY B4OR GV5A"
					.replace(" ", ""));

			final Key key = new SecretKeySpec(decodedKey, "HmacSHA1");

			return totp.generateOneTimePassword(key, Instant.now());

		} catch (Exception e) {
			throw new RuntimeException("OTP generation failed");
		}
	}

	private boolean isOtpValid() {

		List<WebElement> errorPopups = driver.findElements(
				By.xpath("//div[contains(@class,'a-alert-content') and contains(text(),'OTP')]"));

		return errorPopups.isEmpty();
	}
}
