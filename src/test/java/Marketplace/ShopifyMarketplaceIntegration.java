package Marketplace;

import java.time.Duration;
import java.util.Random;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class ShopifyMarketplaceIntegration extends BaseTest {

    @BeforeMethod
    public void preSteps() throws Exception {
        util.login();
        util.NavigateToMarketplaceTab();
    }

    public String integrateMarketplace() throws Exception {
        String randomIntegrationName = null;
        try {
            wait = new WebDriverWait(driver, Duration.ofSeconds(60));
            System.out.println("Clicking on Add Integration Button");

            WebElement addIntegrationBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(text(),'Add Integration')]")));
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
            WebElement popupIntegrationButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.id("integrate-button-1")));
            popupIntegrationButton.click();

            driver.switchTo().window(mainWindowHandle);
            Thread.sleep(2000);

            // Generate random integration name
            randomIntegrationName = "Shopify_" + new Random().nextInt(10000);

            WebElement integrationName = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("name")));
            Thread.sleep(2000);
            integrationName.sendKeys(randomIntegrationName);
            System.out.println("Entered Integration Name: " + randomIntegrationName);

            WebElement storeUrl = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("storeUrl")));
            Thread.sleep(2000);
            storeUrl.sendKeys("oto-sandbox.myshopify.com");
            System.out.println("Entered Store URL: oto-sandbox.myshopify.com");

            WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//*[@id='modal-body']//form/button")));
            Thread.sleep(2000);
            saveBtn.click();

            System.out.println("Clicking on Authorize Button");
            for (int attempt = 0; attempt < 3; attempt++) {
                try {
                    WebElement authorizeBtn = wait.until(ExpectedConditions.elementToBeClickable(
                            By.xpath("//*[@id='modal-body']//button[contains(text(),'Authorize')]")));
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", authorizeBtn);
                    authorizeBtn.click();
                    System.out.println("Clicked on Authorize Button");
                    break;
                } catch (StaleElementReferenceException e) {
                    System.out.println("StaleElementReferenceException on Authorize: Retrying... Attempt: " + (attempt + 1));
                    Thread.sleep(1000);
                }
            }

         // ✅ Wait for Continue with Email button to become enabled first
            wait = new WebDriverWait(driver, Duration.ofSeconds(60));
            System.out.println("Waiting for 'Continue with Email' button to become enabled...");

            WebElement continueWithEmail = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.name("commit")
            ));

            // Wait until the button is enabled (not disabled)
            wait.until(driver -> continueWithEmail.isEnabled());
            System.out.println("'Continue with Email' button is enabled.");

            // ✅ Now enter the email
            System.out.println("Entering Email...");
            WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("account_email")));
            email.clear();
            email.sendKeys("admin@otofulfilment.com");

            // ✅ Scroll and click the button
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", continueWithEmail);
            Thread.sleep(500);
            continueWithEmail.click();

            System.out.println("Clicked on 'Continue with Email' button successfully.");

            
            // Enter Password (handle stale element properly)
            boolean passwordEntered = false;
            for (int attempt = 0; attempt < 3 && !passwordEntered; attempt++) {
                try {
                    wait = new WebDriverWait(driver, Duration.ofSeconds(60));
                    System.out.println("Entering Password (Attempt " + (attempt + 1) + ")");
                    WebElement password = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("account_password")));
                    password.sendKeys("VkU62-Tm_bD4*6K");
                    Thread.sleep(12000);
                    password.sendKeys(Keys.ENTER);
                    passwordEntered = true;
                } catch (StaleElementReferenceException e) {
                    System.out.println("StaleElementReferenceException on Password: Retrying... Attempt: " + (attempt + 1));
                    Thread.sleep(2000);
                }
            }

            // Click Submit
            Thread.sleep(2000);
            wait = new WebDriverWait(driver, Duration.ofSeconds(60));
            WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.id("shopify-step-three-button-submit")));
            submitBtn.click();
            System.out.println("Clicked on Submit Button");

        } catch (Exception e) {
            System.err.println("Error during integration: " + e.getMessage());
        }

        System.out.println("Returning Integration Name: " + randomIntegrationName);
        return randomIntegrationName;
    }

    @Test(priority = 0)
    public void integrateShopifyMarketplace() throws Exception {
        integrateMarketplace();
    }
}
