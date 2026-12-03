package config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigManager {

	private static ConfigManager configManager;
	private Properties properties;
	private static final String CONFIG_PATH = "src/test/resources/config/";

	private ConfigManager() {
		loadProperties();
	}

	public static ConfigManager getInstance() {
		if(configManager == null) {
			synchronized (ConfigManager.class) {
				if(configManager == null) {
					configManager = new ConfigManager();
				}
			}
		}
		
		return configManager;
	}
	private void loadProperties() {
		properties = new Properties();

		String env = System.getProperty("env", "dev");
		String filePath = CONFIG_PATH + env + ".properties";

		try (FileInputStream fis = new FileInputStream(filePath)) {
			properties.load(fis);
			System.out.println("Loaded config for env : " + env);
		} catch (IOException e) {
			throw new RuntimeException("Failed to loas config file: " + filePath, e);
		}

	}
	
	public String getBaseURL() {
		return properties.getProperty("base.url");
	}
	public int getTimeout() {
		return Integer.parseInt(properties.getProperty("timeout"));
	}
	

}
