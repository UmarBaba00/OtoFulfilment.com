package Utility;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;



public class UtilityClass {
	//	protected static WebDriver driver;
	//	protected WebDriverWait wait;
	//
	//	// Constructor to initialize WebDriver and WebDriverWait
	//	public UtilityClass(WebDriver driver) {
	//		this.driver = driver;
	//		this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
	//	}

	private WebDriver driver;
	private WebDriverWait wait;

	public UtilityClass(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
	}


	//Login
	public void login() throws InterruptedException {
		driver.get("https://staging-app.otofulfilment.com/login");
		Thread.sleep(2000);
		driver.findElement(By.id("email")).sendKeys("test@otofulfilment.com");
		Thread.sleep(2000);
		driver.findElement(By.id("password")).sendKeys("PJgrVGptbi3YDm!");
		Thread.sleep(2000);
		driver.findElement(By.id("login")).click();
	}


	//Navigate to the Dashboard
	public void dashboard() {
		driver.get("https://staging-app.otofulfilment.com/dashboard");
	}


	//Navigate to the Order Tab
	public void navigateToOrdersTab() throws InterruptedException {
		System.out.println("Clicking on Order Tab");
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));

		try {
			WebElement openOrder = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("nav-item-orders")));
			wait.until(ExpectedConditions.elementToBeClickable(openOrder));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", openOrder);
			openOrder.click();
			System.out.println("Successfully clicked on the 'Open Orders' tab.");
		} catch (TimeoutException e) {
			System.err.println("The 'Open Orders' element was not clickable within the timeout period.");
			throw e;
		} catch (Exception e) {
			System.err.println("An unexpected error occurred: " + e.getMessage());
			throw e;
		}
	}

	//Navigate to the Picks Tab
	public void NavigateToPicksTab() throws Exception {
		System.out.println("Clicking on Picks Tab");
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));

		try {
			WebElement picks = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("nav-item-picks")));
			wait.until(ExpectedConditions.elementToBeClickable(picks));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", picks);
			Thread.sleep(2000);
			picks.click();

			System.out.println("Successfully clicked on the 'Picks' tab.");
		} catch (TimeoutException e) {
			System.err.println("The 'Picks' element was not clickable within the timeout period.");
			throw e;
		} catch (Exception e) {
			System.err.println("An unexpected error occurred: " + e.getMessage());
			throw e;
		}
	}


	//Navigate to the Product Tab
	//	public void NavigateToProductTab() throws Exception {
	//		System.out.println("Clicking on Product Tab");
	//		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
	//
	//		try {
	//			WebElement product = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("nav-item-inventory")));
	//			wait.until(ExpectedConditions.elementToBeClickable(product));
	//			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", product);
	//			Thread.sleep(2000);
	//			product.click();
	//
	//			System.out.println("Successfully clicked on the 'Product' tab.");
	//		} catch (TimeoutException e) {
	//			System.err.println("The 'Inventory' element was not clickable within the timeout period.");
	//			throw e;
	//		} catch (Exception e) {
	//			System.err.println("An unexpected error occurred: " + e.getMessage());
	//			throw e;
	//		}
	//	}

	//Navigate to the Inventory Tab
	public void NavigateToInventoryTab() throws Exception {
		System.out.println("Clicking on Inventory Tab");
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));

		try {
			WebElement inventory = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("nav-item-inventory")));
			wait.until(ExpectedConditions.elementToBeClickable(inventory));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", inventory);
			Thread.sleep(2000);
			inventory.click();

			System.out.println("Successfully clicked on the 'Product' tab.");
		} catch (TimeoutException e) {
			System.err.println("The 'Inventory' element was not clickable within the timeout period.");
			throw e;
		} catch (Exception e) {
			System.err.println("An unexpected error occurred: " + e.getMessage());
			throw e;
		}
	}



	//Navigate to the Location Tab
	public void NavigateToLocationTab() throws Exception {
		System.out.println("Clicking on Location Tab");
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));

		try {
			WebElement location = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("nav-item-location")));
			wait.until(ExpectedConditions.elementToBeClickable(location));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", location);
			Thread.sleep(2000);
			location.click();

			System.out.println("Successfully clicked on the 'Locations' tab.");
		} catch (TimeoutException e) {
			System.err.println("The 'location' element was not clickable within the timeout period.");
			throw e;
		} catch (Exception e) {
			System.err.println("An unexpected error occurred: " + e.getMessage());
			throw e;
		}
	}

	//Navigate to the Purchase Orders Tab
	public void NavigateToPurchaseOrdersTab() throws Exception {
		System.out.println("Clicking on Purchase Orders Tab");
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));

		try {
			WebElement purchaseOrders = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("nav-item-purchase-orders")));
			wait.until(ExpectedConditions.elementToBeClickable(purchaseOrders));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", purchaseOrders);
			Thread.sleep(2000);
			purchaseOrders.click();

			System.out.println("Successfully clicked on the 'Purchase Orders' tab.");
		} catch (TimeoutException e) {
			System.err.println("The 'purchase orders' element was not clickable within the timeout period.");
			throw e;
		} catch (Exception e) {
			System.err.println("An unexpected error occurred: " + e.getMessage());
			throw e;
		}
	}



	//Navigate to the Marketplace Tab
	public void NavigateToMarketplaceTab() throws Exception {
		System.out.println("Clicking on Marketplace Tab");
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));

		try {
			WebElement marketplace = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("nav-item-marketplaces")));   //If AJAX Call is used (Cropath)
			wait.until(ExpectedConditions.elementToBeClickable(marketplace));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", marketplace);

			Thread.sleep(2000);
			marketplace.click();

			System.out.println("Successfully clicked on the 'Marketplaces' tab.");
		} catch (TimeoutException e) {
			System.err.println("The 'Open Orders' element was not clickable within the timeout period.");
			throw e;
		} catch (Exception e) {
			System.err.println("An unexpected error occurred: " + e.getMessage());
			throw e;
		}
	}

	//Navigate to the Courier Tab
	public void NavigateToCourierTab() throws Exception {
		System.out.println("Clicking on Courier Tab");
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));

		try {
			WebElement courier = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("nav-item-couriers")));
			wait.until(ExpectedConditions.elementToBeClickable(courier));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", courier);

			Thread.sleep(2000);
			courier.click();

			System.out.println("Successfully clicked on the 'Couriers' tab.");
		} catch (TimeoutException e) {
			System.err.println("The 'Couriers' element was not clickable within the timeout period.");
			throw e;
		} catch (Exception e) {
			System.err.println("An unexpected error occurred: " + e.getMessage());
			throw e;
		}
	}

	//Navigate to the Suppliers Tab
	public void NavigateToSupplierTab() throws Exception {
		System.out.println("Clicking on Suppliers Tab");
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));

		try {
			WebElement supplier = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("nav-item-suppliers")));   //If AJAX Call is used (Cropath)
			wait.until(ExpectedConditions.elementToBeClickable(supplier));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", supplier);

			Thread.sleep(2000);
			supplier.click();

			System.out.println("Successfully clicked on the 'Suppliers' tab.");
		} catch (TimeoutException e) {
			System.err.println("The 'Suppliers' element was not clickable within the timeout period.");
			throw e;
		} catch (Exception e) {
			System.err.println("An unexpected error occurred: " + e.getMessage());
			throw e;
		}
	}

	//Navigate to the Shipping Service Tab
	public void NavigateToShippingServiceTab() throws Exception {
		System.out.println("Clicking on Shipping Service Tab");
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));

		try {
			WebElement shippingService = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("nav-item-shipping-services")));
			wait.until(ExpectedConditions.elementToBeClickable(shippingService));
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", shippingService);

			Thread.sleep(2000);
			shippingService.click();

			System.out.println("Successfully clicked on the 'Shipping Service' tab.");
		} catch (TimeoutException e) {
			System.err.println("The 'Shipping Service' element was not clickable within the timeout period.");
			throw e;
		} catch (Exception e) {
			System.err.println("An unexpected error occurred: " + e.getMessage());
			throw e;
		}
	}


}
