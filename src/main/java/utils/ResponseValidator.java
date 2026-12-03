package utils;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

import io.qameta.allure.Step;
import io.restassured.response.Response;

public class ResponseValidator {
	
	private static final Logger logger = LogManager.getLogger(ResponseValidator.class);
	
	//validate http status code
	@Step("Validate response status code: {expectedStatusCode}")
	public static void validateStatusCode(Response response, int expectedStatusCode) {
		logger.info("Validating Status code. Expected- {} and Actual- {}", expectedStatusCode, response.getStatusCode());
		Assert.assertEquals(response.getStatusCode(), expectedStatusCode, "Status code validation failed");
	}
	
	//validate headers
	@Step("Validate response headers")
	public static void validateHeaders(Response response, Map<String, String> expectedHeaders) {
		if (expectedHeaders == null || expectedHeaders.isEmpty()) {
            logger.info("No headers provided for validation");
			return;
        }

        for (Map.Entry<String, String> entry : expectedHeaders.entrySet()) {

            String key = entry.getKey();
            String expectedValue = entry.getValue();

            String actualValue = response.getHeader(key);

            logger.info("Validating headers - Key name: {}, expected value: {} and actual value: {}", key, expectedValue, actualValue);
            Assert.assertEquals(
                    actualValue,
                    expectedValue,
                    "Header validation failed for: " + key);
        }
	}
	
	
//validate response body's field
	@Step("Validate response body fields")
	public static void validateBodyFields(
	        Response response,
	        Map<String, Object> expectedBodyFields) {
	
	    if (expectedBodyFields == null || expectedBodyFields.isEmpty()) {
	        logger.info("No body provided for validation");
	    	return;
	    }
	
	    for (Map.Entry<String, Object> entry : expectedBodyFields.entrySet()) {
	
	        String jsonPath = entry.getKey();
	        Object expectedValue = entry.getValue();
	
	        Object actualValue = response.jsonPath().get(jsonPath);
	        logger.info("Validating response body - Json Path: {}, expected value: {} and actual value: {}", jsonPath, expectedValue, actualValue);
	        Assert.assertEquals(
	                actualValue,
	                expectedValue,
	                "Body validation failed for path: " + jsonPath);
	    }
	}

	//validate json structure
	@Step("Validate response against JSON schema")
	public static void validateJsonSchema(
	        Response response,
	        String schemaFilePath) {
	
		logger.info("Validating JSON schema using file - {}",schemaFilePath);
		response.then()
	    .assertThat()
	    .body(matchesJsonSchemaInClasspath(schemaFilePath));
	}
}

