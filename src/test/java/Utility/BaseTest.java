package Utility;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.openqa.selenium.chrome.ChromeOptions;
import io.github.bonigarcia.wdm.WebDriverManager;

public class BaseTest {
    public WebDriver driver;
    public WebDriverWait wait;
    public UtilityClass util;  // Make this accessible in child classes

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();

        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        util = new UtilityClass(driver);  // Initialize UtilityClass with driver
    }

//	@BeforeClass
//	public void setUp() {
//	    WebDriverManager.chromedriver().setup();
//	    
//	    ChromeOptions options = new ChromeOptions();
//	    
//	    // Use a unique user data directory to prevent session conflicts
//	    options.addArguments("--user-data-dir=" + System.getProperty("java.io.tmpdir") + "/chrome-profile-" + System.currentTimeMillis());
//	    
//	    // Headless mode (optimized for GitHub Actions)
//	    options.addArguments("--headless=new");  // Use "new" headless mode for better performance
//	    options.addArguments("--disable-gpu");   // Prevents GPU-related issues in headless mode
//	    options.addArguments("--no-sandbox");    // Required for running in Docker/GitHub Actions
//	    options.addArguments("--disable-dev-shm-usage"); // Prevents shared memory issues
//	    options.addArguments("--remote-allow-origins=*"); // Allows running in CI/CD environments
//
//	    driver = new ChromeDriver(options); // Launch Chrome with options
//	    driver.manage().window().maximize();
//	    wait = new WebDriverWait(driver, Duration.ofSeconds(20));
//
//	    util = new UtilityClass(driver);
//	}
//    
//    
//    @AfterClass
//    public void tearDown() {
//        if (driver != null) {
//            driver.quit();
//            System.out.println("Browser closed");
//        }
//    }
}
