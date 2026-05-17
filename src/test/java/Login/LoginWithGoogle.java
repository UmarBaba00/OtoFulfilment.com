package Login;
import java.time.Duration;

import Utility.BaseTest;
import org.testng.annotations.Test;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import Utility.EncryptionUtil;
import Utility.UtilityClass;


public class LoginWithGoogle extends BaseTest {
	WebDriverWait wait;
	UtilityClass util;

	@Test(priority = 0)
	public void loginWithGoogle() throws Exception {
		// Login
		driver.get("https://staging-app.otofulfilment.com/login");

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		System.out.println("Waiting for Login With Google button");

		WebElement loginWithGoogleBtn = wait.until(
				ExpectedConditions.elementToBeClickable(By.id("googleLogin"))
				);
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", loginWithGoogleBtn);

		Thread.sleep(1000);

		System.out.println("Trying click using Actions class");
		Actions actions = new Actions(driver);
		actions.moveToElement(loginWithGoogleBtn).click().build().perform();

		Thread.sleep(3000); // wait for popup


		// Handle popup window
		String mainWindowHandle = driver.getWindowHandle();
		for (String handle : driver.getWindowHandles()) {
			if (!handle.equals(mainWindowHandle)) {
				driver.switchTo().window(handle);
				break;
			}
		}

		wait = new WebDriverWait(driver, Duration.ofSeconds(40));
		System.out.println("Entering Email");
		WebElement email = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("identifierId")));
		email.sendKeys("hamza.ijaz@otofulfilment.com");

		wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		System.out.println("Clicking on Next Button");
		WebElement nextBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("identifierNext")));
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nextBtn);
		nextBtn.click();
		
		wait = new WebDriverWait(driver, Duration.ofSeconds(40));
		System.out.println("Entering Password");

		// Decrypt the encrypted password
		String encryptedPassword = "RS1dZ27rHTnfsO/2ZHXm9g==";
		String decryptedPassword = EncryptionUtil.decrypt(encryptedPassword);

		WebElement password = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("Passwd")));
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", password);
		Thread.sleep(1000);
		password.sendKeys(decryptedPassword);


		wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		System.out.println("Clicking on Next Button");
		WebElement passNextBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("passwordNext")));
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", passNextBtn);
		passNextBtn.click();

		//Switch back to the main window
		driver.switchTo().window(mainWindowHandle);

		//wait for URL or dashboard element
		wait.until(ExpectedConditions.urlContains("/dashboard"));

		wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath("//*[contains(text(),'Dashboard')]")
				));
		System.out.println("Login successful, redirected to dashboard");

	}


	public static void main(String[] args) throws Exception {
		// TODO Auto-generated method stub
		LoginWithGoogle l = new LoginWithGoogle();
		l.loginWithGoogle();


	}

}
