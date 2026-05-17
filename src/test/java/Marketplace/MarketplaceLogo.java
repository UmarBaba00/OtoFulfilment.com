package Marketplace;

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

public class MarketplaceLogo extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.NavigateToMarketplaceTab();
	}

	@Test(priority = 0)
	public void marketplaceLogoDisplay() {
		try {
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));

			// Locate the marketplace logo
			WebElement marketplaceLogo = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.xpath("//div[@data-field='marketplace']//img[@alt='amazon'][1]")
					));

			// Highlight the logo using JavaScript
			JavascriptExecutor js = (JavascriptExecutor) driver;
			js.executeScript("arguments[0].style.border='3px solid red'", marketplaceLogo);

			// Verify if logo is displayed
			Assert.assertTrue(marketplaceLogo.isDisplayed(), "❌ Marketplace logo is not displayed!");
			System.out.println("✅ Marketplace logo is displayed successfully and highlighted.");

		} catch (Exception e) {
			System.err.println("❌ Error occurred: " + e.getMessage());
			Assert.fail("Test failed due to exception: " + e.getMessage());
		}
	}

}
