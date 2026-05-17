package Order;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Duration;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class PrintInvoice extends BaseTest {

	@BeforeMethod
	public void preSteps() throws Exception {
		util.login();
		util.navigateToOrdersTab();
	}

	@Test
	public void printInvoice() {

		try {
			wait = new WebDriverWait(driver, Duration.ofSeconds(40));

			// ---------- Create Order ----------
			AddOrder addOrderHelper = new AddOrder();
			addOrderHelper.driver = this.driver;
			addOrderHelper.wait = this.wait;
			addOrderHelper.util = this.util;

			String orderNumber = addOrderHelper.addOrder();
			System.out.println("Newly Created Order Number: " + orderNumber);

			Assert.assertNotNull(orderNumber, "Order not created!");

			Thread.sleep(6000);

			List<WebElement> rows = wait.until(
					ExpectedConditions.presenceOfAllElementsLocatedBy(
							By.xpath("//div[@role='row' and @data-rowindex]")
							)
					);

			boolean foundPendingOrder = false;
			String parentWindow = driver.getWindowHandle();

			for (WebElement row : rows) {

				String rowIndex = row.getAttribute("data-rowindex");

				String rowOrderNumber = row.findElement(
						By.xpath(".//div[@data-field='orderNumber']")
						).getText().trim();

				String status = row.findElement(
						By.xpath(".//div[@data-field='status']//span")
						).getText().trim();

				if (status.equalsIgnoreCase("pending") && rowOrderNumber.equals(orderNumber)) {

					foundPendingOrder = true;

					// ================= FIX: Reset scroll & safely click Print Invoice =================
					System.out.println("Resetting vertical scroll to top");
					WebElement tableContainer = driver.findElement(
							By.xpath("//div[contains(@class,'MuiDataGrid-virtualScroller')]")
							);
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollTop = 0;", tableContainer);
					Thread.sleep(500);

					WebElement printInvoiceIcon = wait.until(
							ExpectedConditions.elementToBeClickable(
									By.id("invoice-row-" + rowIndex + "-button")
									)
							);
					printInvoiceIcon.click();

					// Switch to PDF window
					wait.until(driver -> driver.getWindowHandles().size() > 1);

					for (String window : driver.getWindowHandles()) {
						if (!window.equals(parentWindow)) {
							driver.switchTo().window(window);
							break;
						}
					}

					Thread.sleep(4000);

					// ---------- Get PDF URL ----------
					String pdfUrl = driver.getCurrentUrl();
					System.out.println("Invoice PDF URL: " + pdfUrl);

					Assert.assertTrue(
							pdfUrl.toLowerCase().contains(".pdf"),
							"Invoice PDF did not open"
							);

					// ---------- Extract PDF File Name ----------
					URL url = new URL(pdfUrl);
					String pdfFileName = new File(url.getPath()).getName();
					System.out.println("Extracted PDF File Name: " + pdfFileName);

					// ---------- Download PDF programmatically ----------
					String downloadDir = "C:\\Users\\admin\\Downloads";
					File downloadedPdf = new File(downloadDir + File.separator + pdfFileName);

					HttpURLConnection httpConn = (HttpURLConnection) url.openConnection();
					httpConn.setRequestProperty("User-Agent", "Mozilla/5.0");
					InputStream inputStream = httpConn.getInputStream();
					FileOutputStream outputStream = new FileOutputStream(downloadedPdf);

					byte[] buffer = new byte[4096];
					int bytesRead = -1;
					while ((bytesRead = inputStream.read(buffer)) != -1) {
						outputStream.write(buffer, 0, bytesRead);
					}

					outputStream.close();
					inputStream.close();
					httpConn.disconnect();

					System.out.println("Invoice PDF downloaded successfully via URL");

					// ---------- Verify PDF exists ----------
					Assert.assertTrue(downloadedPdf.exists(), "Invoice PDF not found in Downloads folder");

					// ---------- Read PDF & Verify Order Number ----------
					PDDocument document = PDDocument.load(downloadedPdf);
					PDFTextStripper stripper = new PDFTextStripper();
					String pdfText = stripper.getText(document);
					document.close();

					// Print the entire PDF text to console
					System.out.println("------ PDF Content Start ------");
					System.out.println(pdfText);
					System.out.println("------ PDF Content End ------");

					// Verify that the PDF contains the Order Number
					Assert.assertTrue(
							pdfText.contains(orderNumber),
							"Order number NOT found in Invoice PDF"
							);

					System.out.println("Order number verified inside Invoice PDF");


					driver.close();
					driver.switchTo().window(parentWindow);
					break;
				}
			}

			Assert.assertTrue(
					foundPendingOrder,
					"No pending order found matching the newly created order number."
					);

		} catch (Exception e) {
			Assert.fail("Error during Print Invoice flow: " + e.getMessage());
		}
	}
}
