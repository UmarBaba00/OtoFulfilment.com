package Courier;

import java.security.Key;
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

import com.eatthepath.otp.TimeBasedOneTimePasswordGenerator;

import Utility.BaseTest;

public class CourierIntegration extends BaseTest {
	
	@Test(priority = 0)
	public void addCourierIntegration() throws Exception {
		util.login();
		util.NavigateToCourierTab();
		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Clicking on Add Integration Button");

			WebElement addIntegrationBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("add-courier-integration-button")));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addIntegrationBtn);
			addIntegrationBtn.click();

			// Handle popup window
			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			WebElement popupIntegrateCouriersButton = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("integrate-amazon-button")));
			popupIntegrateCouriersButton.click();

			driver.switchTo().window(mainWindowHandle);

			Thread.sleep(2000);

			// Generate random integration name
			String randomIntegrationName = "Courier_" + new Random().nextInt(10000);

			Thread.sleep(2000);
			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			WebElement integrationName = wait.until(ExpectedConditions.presenceOfElementLocated(
					By.id("name")));
			integrationName.sendKeys(randomIntegrationName);
			System.out.println("Entered Integration Name: " + randomIntegrationName);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			WebElement courierDropdown = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("amazonCountry-select-rw")));
			courierDropdown.click();

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			WebElement ukOption = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("option-5")));
			ukOption.click();

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("amazon-shipping-step-one-form-button-submit")));
			submitBtn.click();

			System.out.println("Clicking on Authorize Button");
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			for (int attempt = 0; attempt < 3; attempt++) {
				try {
					WebElement authorizeBtn = wait.until(ExpectedConditions.elementToBeClickable(
							By.id("amazon-courier-step-two-button-authorize")
							));
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", authorizeBtn);
					authorizeBtn.click();
					System.out.println("Clicked on Authorize Button");
					break;
				} catch (StaleElementReferenceException e) {
					System.out.println("StaleElementReferenceException: Retrying... Attempt: " + (attempt + 1));
					Thread.sleep(1000);
				}
			}

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Email");
			WebElement email = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("ap_email")));
			email.sendKeys("admin@otofulfilment.com");
			email.sendKeys(Keys.ENTER);

			wait = new WebDriverWait(driver, Duration.ofSeconds(60));
			System.out.println("Entering Password");
			WebElement password = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("ap_password")));
			password.sendKeys("ZSUmpyGN6vy4db");
			password.sendKeys(Keys.ENTER);

		} catch (Exception e) {
			System.err.println("Error during integration: " + e.getMessage());
		}
	}


	@Test(priority = 1)
	public void enterOtp() {
		try {
			boolean otpSubmitted = false;
			int maxRetries = 5;
			int attempts = 0;

			while (!otpSubmitted && attempts < maxRetries) {
				attempts++;

				WebElement otpInputField = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.id("auth-mfa-otpcode")));

				int otp = generateOtp();
				System.out.println("Attempt " + attempts + ": The OTP is: " + otp);

				otpInputField.clear();
				otpInputField.sendKeys(String.valueOf(otp));

				WebElement authSigninButton = wait.until(ExpectedConditions.elementToBeClickable(
						By.id("auth-signin-button")));
				authSigninButton.click();

				Thread.sleep(2000); // Wait for any potential error popup to appear

				if (isOtpValid()) {
					otpSubmitted = true;
					System.out.println("Marketplace integration completed successfully!");
				} else {
					System.out.println("Invalid or expired OTP. Retrying after 15 seconds...");
					Thread.sleep(10000); // Wait 15 seconds before generating the next OTP
				}
			}

			if (!otpSubmitted) {
				throw new RuntimeException("Failed to submit OTP after " + maxRetries + " attempts.");
			}

		} catch (Exception e) {
			System.err.println("Error during OTP submission: " + e.getMessage());
		}
	}


	private int generateOtp() {
		int otp = 0;
		try {
			final TimeBasedOneTimePasswordGenerator totp = new TimeBasedOneTimePasswordGenerator();
			Base32 base32 = new Base32();
			final byte[] decodedKey = base32.decode("OIQP BFYV ZECA 3M4F QIUZ VFHO 7VHK IZG7 7H3H 6T2T EVKY B4OR GV5A".replace(" ", ""));
			final Key key = new SecretKeySpec(decodedKey, "HmacSHA1");
			otp = totp.generateOneTimePassword(key, Instant.now());
		} catch (Exception e) {
			System.err.println("Error generating OTP: " + e.getMessage());
		}
		return otp;
	}

	private boolean isOtpValid() {
		try {
			List<WebElement> errorPopups = driver.findElements(
					By.xpath("//div[contains(@class, 'a-alert-content') and contains(text(), 'OTP')]")
					);
			return errorPopups.isEmpty(); // If no error popup, OTP is valid
		} catch (Exception e) {
			System.err.println("Error checking OTP validity: " + e.getMessage());
			return false; // Be safe and assume invalid if unexpected error
		}
	}





	@Test(priority = 2)
	public void selectAccount() {
		try {
			WebElement ukOption = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//button[.//span[text()='United Kingdom']]")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", ukOption);
			ukOption.click();
			
			// Get the kat-button shadow host element
			WebElement shadowHost = driver.findElement(By.cssSelector("kat-button[data-test='confirm-selection']"));

			// Use JavaScript to access the shadow root and find the inner button
			JavascriptExecutor js = (JavascriptExecutor) driver;
			WebElement selectAccountBtn = (WebElement) js.executeScript(
			    "return arguments[0].shadowRoot.querySelector('button')", shadowHost);
			selectAccountBtn.click();
			
			WebElement email = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@id='ap_email']")));
			email.sendKeys("admin@otofulfilment.com");
			email.sendKeys(Keys.ENTER);

			WebElement password = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@id='ap_password']")));
			password.sendKeys("ZSUmpyGN6vy4db");
			password.sendKeys(Keys.ENTER);

			enterOtp();

			WebElement checkbox = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("katal-id-0")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", checkbox);
			checkbox.click();

			WebElement confirmBtn = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//*[@id=\"navigationBar\"]/kat-button[2]/button")
					));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", confirmBtn);
			confirmBtn.click();

			// Handle popup window
			String mainWindowHandle = driver.getWindowHandle();
			for (String handle : driver.getWindowHandles()) {
				if (!handle.equals(mainWindowHandle)) {
					driver.switchTo().window(handle);
					break;
				}
			}

			WebElement submitBtn3 = wait.until(ExpectedConditions.elementToBeClickable(
					By.id("couriers-step-three-button-submit")
					));

			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", submitBtn3);
			submitBtn3.click();
			
			// Verify success message
            WebElement successMsg = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//div[contains(text(),'Integration completed successfully')]")
            ));
            String successText = successMsg.getText().trim();

            String expectedMsg = "Integration completed successfully";
            Assert.assertEquals(successText, expectedMsg, 
                    "Success message mismatch! Expected: " + expectedMsg + " but Found: " + successText);
            
         // Print success message if assertion passes
            System.out.println("Integration completed successfully. Message displayed: " + successText);

		}catch (Exception e){
			System.err.println("Error Couriers Integration: " + e.getMessage());
		}
	}

}
