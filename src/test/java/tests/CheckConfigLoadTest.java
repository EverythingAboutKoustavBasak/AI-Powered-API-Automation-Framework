package tests;

import org.testng.annotations.Test;

import config.ConfigManager;

public class CheckConfigLoadTest extends BaseTest{
	
	@Test
	public void checkConfigPropertiesLoad() {
		ConfigManager config = ConfigManager.getInstance();
	
		System.out.println(config.getBaseURL());
		System.out.println(config.getTimeout());
	
	}

}
