package tests;

import java.util.HashMap;
import java.util.Map;

//import org.testng.annotations.Test;
//
//import client.ApiClient;
//import io.restassured.response.Response;
//import utils.ResponseValidator;
//
//public class demoAiTest extends BaseTest{

//	@Test(description = "Verify the java and python bridge created successfully")
//	public void demoAiBridgeTest() {
//		
//		Response response = ApiClient.get("/posts", Map.of("userId", 1));
//		
//		ResponseValidator.validateStatusCode(response, 200);
//		
//		AIInputWriter.writeInput("demoAiBridgeTest2", "/posts", response.getStatusCode(), response.asPrettyString());
//		
//		AIProcessRunner.runPythonAI();
//		
//		Map<String, Object> aiResult = AIResultReader.readResult();
//		System.out.println("Generated Test - \n"+ aiResult.get("generatedTestCode"));
//	}

//gemini genarate test cases
//	  @Test
//	    public void shouldCreatePost() {
//	        ApiClient apiClient = new ApiClient();
//	        ResponseValidator validator = new ResponseValidator();
//
//	        String payload = "{\n" +
//	                "  \"title\": \"AI Ready Framework\",\n" +
//	                "  \"body\": \"Dynamic Payload Test\",\n" +
//	                "  \"userId\": 1\n" +
//	                "}";
//
//	        Map<String, String> headers = new HashMap<>();
//	        headers.put("Content-Type", "application/json");
//	        Response response = apiClient.post("/posts", payload, headers);
//
//	        validator.validateStatusCode(response, 201);
//	        Map<String, Object> expectedFields = new HashMap<>();
//	        expectedFields.put("id", 101);
//	        expectedFields.put("title", "AI Ready Framework");        expectedFields.put("body", "Dynamic Payload Test");
//	        expectedFields.put("userId", 1);
//	        validator.validateBodyFields(response, expectedFields);
//	    }

//gemini generated code after updating the system promt

import org.testng.annotations.Test;

import client.ApiClient;
import io.restassured.response.Response;
import utils.ResponseValidator;

public class demoAiTest extends BaseTest {

	@Test
	public void shouldCreatePost() {
		ApiClient apiClient = new ApiClient();
		ResponseValidator validator = new ResponseValidator();

		String payload = "{\"title\":\"AI Ready Framework\",\"body\":\"Dynamic Payload Test\",\"userId\":1}";
		Map<String, String> headers = null;
		Response response = apiClient.post("/posts", payload, headers);

		validator.validateStatusCode(response, 201);
		Map<String, Object> expectedFields = new HashMap<>();
		expectedFields.put("id", 101);
		expectedFields.put("title", "AI Ready Framework");
		expectedFields.put("body", "Dynamic Payload Test");
		expectedFields.put("userId", 1);
		validator.validateBodyFields(response, expectedFields);
	}
}

//}
