package tests;

import java.util.HashMap;
import java.util.Map;

import org.testng.annotations.Test;

import client.ApiClient;
import io.restassured.response.Response;
import utils.ResponseValidator;

public class ResponseValidatorTest extends BaseTest{
	
	@Test
	public void testResponseValidator() {
		
		Map<String, Object> queryParams = new HashMap<>();
		queryParams.put("id", 3);
		
		Response response = ApiClient.get("/posts", queryParams);
		
		//validate status code
		ResponseValidator.validateStatusCode(response, 200);
		
		Map<String, Object> expectedBodyFiled = new HashMap<>();
		expectedBodyFiled.put("[0].id", 3);
		expectedBodyFiled.put("[0].userId", 1);
		
		//validate body field
		ResponseValidator.validateBodyFields(response, expectedBodyFiled);
		
		
		//validae response schema
		ResponseValidator.validateJsonSchema(response, "schema/post-schema.json");
		
		
		
		
	}

}
