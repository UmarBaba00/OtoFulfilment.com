package Login;

import org.testng.annotations.Test;
import Utility.BaseTest;

public class Login extends BaseTest {
	
	
	@Test(priority = 0)
	public void login() throws InterruptedException {
		util.login();
		
	}	

}
