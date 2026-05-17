package Order;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class PickOrders extends BaseTest {

    // Store Pick Number for AfterMethod
    private String pickNumber;

    @BeforeMethod
    public void preSteps() throws Exception {
        util.login();
        util.navigateToOrdersTab();
    }

    // ================== MAIN METHOD ==================
    public String[] pickOrdersAndReturnNumbers() {

        try {
            wait = new WebDriverWait(driver, Duration.ofSeconds(40));

            // CREATE ORDER HELPER
            AddOrder addOrderHelper = new AddOrder();
            addOrderHelper.driver = this.driver;
            addOrderHelper.wait = this.wait;
            addOrderHelper.util = this.util;

            // ================== CREATE ORDER 1 ==================
            String order1 = addOrderHelper.addOrder();
            Assert.assertNotNull(order1, "Order 1 NOT created!");
            System.out.println("Created Order 1: " + order1);

            Thread.sleep(5000);

            // ================== CREATE ORDER 2 ==================
            String order2 = addOrderHelper.addOrder();
            Assert.assertNotNull(order2, "Order 2 NOT created!");
            System.out.println("Created Order 2: " + order2);

            Thread.sleep(6000);

            // ================== SELECT BOTH ORDERS ==================
            selectOrderByNumber(order1);
            selectOrderByNumber(order2);

            // ================== CLICK START PICK ==================
            WebElement startPickBtn = driver.findElement(By.id("start-pick-button"));
            startPickBtn.click();
            System.out.println("Clicked Start Picks button...");

            // ================== WAIT FOR SUCCESS MESSAGE ==================
            WebElement successMessage = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//*[contains(text(),'started successfully!')]")
                    )
            );

            String successText = successMessage.getText();
            System.out.println("Success Message: " + successText);

            // ================== EXTRACT PICK NUMBER ==================
            pickNumber = successText.replaceAll(".*(PICK-\\d+).*", "$1");
            System.out.println("Extracted Pick Number: " + pickNumber);

            // ✅ RETURN ORDER1 + ORDER2 + PICK NUMBER
            return new String[]{order1, order2, pickNumber};

        } catch (Exception e) {
            Assert.fail("Error during pick order: " + e.getMessage());
            return null;
        }
    }

    // ================== TEST ==================
    @Test
    public void pickOrders() {

        String[] result = pickOrdersAndReturnNumbers();

        Assert.assertNotNull(result, "Returned data should not be null");

        System.out.println("Returned Data:");
        System.out.println("Order 1 → " + result[0]);
        System.out.println("Order 2 → " + result[1]);
        System.out.println("Pick Number → " + result[2]);
    }

    // ================== POST STEPS ==================
    @AfterMethod
    public void postSteps() {

        try {
            if (pickNumber == null) {
                System.out.println("Pick Number is null, skipping post steps.");
                return;
            }

            // Navigate to Picks Tab
            util.NavigateToPicksTab();
            System.out.println("Navigated to Picks Tab");

            // Find Pick Number in table
            WebElement pickCell = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//div[@data-field='pickNumber' and normalize-space()='" + pickNumber + "']")
                    )
            );

            // Highlight Pick Number
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].style.border='3px solid green'", pickCell);

            System.out.println("Pick Number " + pickNumber + " found in Picks table.");

        } catch (Exception e) {
            Assert.fail("Post-step failed: " + e.getMessage());
        }
    }

    // ================== HELPER METHODS ==================

    // SELECT ORDER BY ORDER NUMBER
    private void selectOrderByNumber(String orderNumber) throws Exception {

        do {
            List<WebElement> rows = driver.findElements(
                    By.xpath("//div[contains(@class,'MuiDataGrid-row')]")
            );

            for (WebElement row : rows) {

                String rowOrder = row.findElement(
                        By.xpath(".//div[@data-field='orderNumber']")
                ).getText().trim();

                if (rowOrder.equals(orderNumber)) {

                    WebElement checkbox = row.findElement(
                            By.xpath(".//input[@type='checkbox']")
                    );

                    if (!checkbox.isSelected()) {
                        checkbox.click();
                    }

                    System.out.println("Selected Order: " + orderNumber);
                    return;
                }
            }

        } while (goToNextPage());

        Assert.fail("Order NOT found in table: " + orderNumber);
    }

    // PAGINATION HANDLER
    private boolean goToNextPage() {

        try {
            WebElement nextBtn = driver.findElement(
                    By.xpath("//button[@aria-label='Go to next page']")
            );

            if (nextBtn.isEnabled()) {
                nextBtn.click();

                wait.until(ExpectedConditions.invisibilityOfElementLocated(
                        By.cssSelector(".MuiCircularProgress-root")
                ));

                return true;
            }

        } catch (Exception ignored) {}

        return false;
    }
}
