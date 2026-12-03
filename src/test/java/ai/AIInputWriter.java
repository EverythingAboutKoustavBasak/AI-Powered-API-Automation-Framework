package ai;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.apache.logging.log4j.ThreadContext;

import com.fasterxml.jackson.databind.ObjectMapper;

public class AIInputWriter {
	
	/*
	 * 
	 * Sends test execution data to Python
	 * 
	 * Java writes test failure information.
	 * 
	 * Responsibility: Collect relevant API test execution(mainly fails tests) information from Java and write it into input.json.
	 * 
	 * Java → Collects failure details → Writes input.json
	 * 
	 * Java writes test failure information.
	 */
	
	
	private static final String INPUT_PATH = "ai/io/input.json";
	
	public static void writeInput(String testName, String endPoint, int statusCode, String responseBody) {
	
		Map<String, Object> input = new HashMap<String, Object>();
		
		input.put("correlationId", ThreadContext.get("correlationId"));
		input.put("testName", testName);
		input.put("endpoint", endPoint);
		input.put("httpStatus", statusCode);
		input.put("responseBody", responseBody);
		input.put("logsPath", "logs/api-automation.log");
		
		ObjectMapper mapper = new ObjectMapper();

		try {
			mapper.writerWithDefaultPrettyPrinter()
			      .writeValue(new File(INPUT_PATH), input);
		} catch (IOException e) {
			throw new RuntimeException("Failed to write the AI input.json", e);
		}
	};
	
	
	

	
	
	

}
