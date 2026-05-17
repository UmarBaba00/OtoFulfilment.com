package Order;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Utility.BaseTest;

public class MergeOrder extends BaseTest {

    @BeforeMethod
    public void preSteps() throws Exception {
        util.login();
        util.navigateToOrdersTab();
    }

    // NEW METHOD TO RETURN BOTH ORDERS (Reusable in other test cases)
    public String[] mergeOrdersAndReturnNumbers() {
        try {
            wait = new WebDriverWait(driver, Duration.ofSeconds(40));

            // CREATE ORDER 1
            AddOrder addOrderHelper = new AddOrder();
            addOrderHelper.driver = this.driver;
            addOrderHelper.wait = this.wait;
            addOrderHelper.util = this.util;

            String order1 = addOrderHelper.addOrder();
            Assert.assertNotNull(order1, "Order 1 NOT created!");
            System.out.println("Created Order 1: " + order1);

            Thread.sleep(5000);

            // CREATE ORDER 2
            String order2 = addOrderHelper.addOrder();
            Assert.assertNotNull(order2, "Order 2 NOT created!");
            System.out.println("Created Order 2: " + order2);

            Thread.sleep(6000);

            // SELECT BOTH ORDERS
            selectOrderByNumber(order1);
            selectOrderByNumber(order2);

            // MERGE BUTTON
            WebElement mergeBtn = driver.findElement(By.id("merge-orders-button"));
            mergeBtn.click();
            System.out.println("Clicked Merge Orders button...");

            // SUCCESS MESSAGE
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[contains(text(),'Orders merged successfully')]")
            ));

            System.out.println("Orders merged successfully ✔");

            // VERIFY MERGED
            verifyBothOrdersMerged(order1, order2);

            // 🔥 RETURN BOTH ORDERS FOR FUTURE TEST CASES
            return new String[]{order1, order2};

        } catch (Exception e) {
            Assert.fail("Error during merge order: " + e.getMessage());
            return null;
        }
    }

    // ================== ORIGINAL TEST (optional) ===================
    @Test
    public void mergeOrder() {
        String[] orders = mergeOrdersAndReturnNumbers();

        Assert.assertNotNull(orders, "Order numbers should not be null");

        System.out.println("Returned Order Numbers:");
        System.out.println("Order 1 → " + orders[0]);
        System.out.println("Order 2 → " + orders[1]);
    }


    // FIND ORDER AND CLICK CHECKBOX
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
                    checkbox.click();
                    System.out.println("Selected Order: " + orderNumber);
                    return;
                }
            }

        } while (goToNextPage());

        Assert.fail("Order NOT found in table: " + orderNumber);
    }

    // PAGINATION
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

    // VERIFY MERGED STATUS
    private void verifyBothOrdersMerged(String order1, String order2) {

        String[] orders = {order1, order2};
        boolean[] merged = {false, false};

        System.out.println("Verifying merged status for: " + order1 + " and " + order2);

        for (int attempt = 1; attempt <= 6; attempt++) {

            System.out.println("Attempt " + attempt + " of 6");

            driver.navigate().refresh();
            try { Thread.sleep(5000); } catch (Exception ignored) {}

            List<WebElement> rows = driver.findElements(
                    By.xpath("//div[contains(@class,'MuiDataGrid-row')]")
            );

            for (int i = 0; i < orders.length; i++) {

                if (merged[i]) continue;

                String currentOrder = orders[i];

                for (WebElement row : rows) {

                    String rowOrder = row.findElement(
                            By.xpath(".//div[@data-field='orderNumber']")
                    ).getText().trim();

                    if (rowOrder.equals(currentOrder)) {

                        String status = row.findElement(
                                By.xpath(".//div[@data-field='status']")
                        ).getText().trim();

                        System.out.println("Status of " + currentOrder + ": " + status);

                        if (status.equalsIgnoreCase("merged")) {
                            merged[i] = true;
                            System.out.println("Order " + currentOrder + " is MERGED");
                        }

                        break;
                    }
                }
            }

            if (merged[0] && merged[1]) {
                System.out.println("BOTH ORDERS ARE SUCCESSFULLY MERGED");
                return;
            }

            System.out.println("Waiting before next check...\n");
            try { Thread.sleep(5000); } catch (Exception ignored) {}
        }

        if (!merged[0] && !merged[1])
            Assert.fail("Neither " + order1 + " nor " + order2 + " updated to MERGED!");

        if (!merged[0])
            Assert.fail("Order " + order1 + " did NOT update to MERGED!");

        if (!merged[1])
            Assert.fail("Order " + order2 + " did NOT update to MERGED!");
    }
}
