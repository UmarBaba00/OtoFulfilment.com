package Login;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import Utility.UtilityClass;
import io.github.bonigarcia.wdm.WebDriverManager;

public class LoginWithSeleniumGrid {
	WebDriver driver;
	WebDriverWait wait;
	//	CreateOrder createOrder;
	UtilityClass util;
	//	    Action action;
	
	@BeforeClass
	public void setUp() throws MalformedURLException {
//		WebDriverManager.chromedriver().setup();
//		driver = new ChromeDriver(); // Invoke Chrome Browser
		
		 // Set the Grid URL
        URL gridUrl = new URL("http://16.171.55.210:4444/");

        // Desired capabilities for browser
        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setBrowserName("chrome");

        // Remote WebDriver
        WebDriver driver = new RemoteWebDriver(gridUrl, capabilities);
		driver.manage().window().maximize();
		wait = new WebDriverWait(driver, Duration.ofSeconds(20));
		//		createOrder = new CreateOrder(driver); // Initialize the UtilityClass
		util = new UtilityClass(driver);
	}
	
	@Test(priority = 0)
	public void login() throws InterruptedException {
		util.login();
		
	}


	public static void main(String[] args) throws InterruptedException {
		// TODO Auto-generated method stub
		Login l = new Login();
		l.setUp();
		l.login();

	}

}
