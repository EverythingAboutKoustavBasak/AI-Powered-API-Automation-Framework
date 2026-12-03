package tests;

import java.util.HashMap;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

import client.ApiClient;
import io.restassured.response.Response;

public class CheckApiClientTest extends BaseTest{
	
//	@Test
//	public void testGetAllPosts() {
//		System.out.println("Test Execution Start {{testGetAllPosts}} ");
//		Response response = ApiClient.get("/posts");
//		
//		Assert.assertEquals(response.getStatusCode(), 200);
//		
//		System.out.println(response.asPrettyString());
//		System.out.println("Test Execution End {{testGetAllPosts}} ");
//	}
//
//	@Test
//	public void testGetPostById() {
//		System.out.println("Test Execution Start {{testGetPostById}} ");
//		Response response = ApiClient.get("/posts", 10);
//		
//		Assert.assertEquals(response.getStatusCode(), 200);
//		Assert.assertEquals(response.jsonPath().getInt("id"), 10);
//		System.out.println("Test Execution End {{testGetPostById}} ");
//	}
//	
//	@Test
//	public void testCreatePost() {
//		System.out.println("Test Execution Start {{testCreatePost}} ");
//		String payload = "{\r\n"
//				+ "  \"userId\": 1,\r\n"
//				+ "  \"id\": 1,\r\n"
//				+ "  \"title\": \"API Automation\",\r\n"
//				+ "  \"body\": \"Rest API Automation\"\r\n"
//				+ "}";
//		
//		Response response = ApiClient.post("/posts", payload);
//		
//		Assert.assertEquals(response.statusCode(), 201);
//		
//		System.out.println(response.asPrettyString());
//		System.out.println("Test Execution End {{testCreatePost}} ");			
//	}
//	
//	@Test
//	public void testUpdatePost() {
//		System.out.println("Test Execution Start {{testUpdatePost}} ");
//		String payload = "{\r\n"
//				+ "  \"userId\": 1,\r\n"
//				+ "  \"id\": 1,\r\n"
//				+ "  \"title\": \"Updated Title\",\r\n"
//				+ "  \"body\": \"Updated Body\"\r\n"
//				+ "}";
//		
//		Response response = ApiClient.put("/posts", payload, 10);
//		
//		
//		Assert.assertEquals(response.getStatusCode(), 200);
//		System.out.println("Test Execution End {{testUpdatePost}} ");
//	}
//	
	@Test
	public void testDeletePost() {
		System.out.println("Test Execution Start {{testDeletePost}} ");
		Response response = ApiClient.delete("/posts", 10);
		Assert.assertEquals(response.getStatusCode(), 200);
		System.out.println("Test Execution End {{testDeletePost}} ");
	}
	
	
	//updated test cases after introduce the request builder layer
	
	@Test
	public void testGetWithDynamicQueryParams() {
		System.out.println("Test case Started - {{testGetWithQueryParams}}");
		
		Map<String, Object> queryParams = new HashMap<>();
		queryParams.put("userId", 10);
		
		Response res = ApiClient.get("/posts", queryParams);
//		System.out.println(res.asPrettyString());
		Assert.assertEquals(res.getStatusCode(), 200);
		
		System.out.println("Test case End - {{testGetWithQueryParams}}");
	}
	
	@Test
	public void testPostWithDynamicPayload() {
		System.out.println("Test case Started - {{testPostWithDynamicPayload}}");
		String payload = "{\r\n"
		+ "  \"userId\": 1,\r\n"
		+ "  \"id\": 1,\r\n"
		+ "  \"title\": \"API Automation\",\r\n"
		+ "  \"body\": \"Rest API Automation\"\r\n"
		+ "}";
		
		Map<String, String> headers = new HashMap<String, String>();
		headers.put("custome-header", "AI-Test-Automation");
		
		Response res = ApiClient.post("/posts", payload, headers);
		System.out.println(res.asPrettyString());
		
Assert.assertEquals(res.getStatusCode(), 201);
		
		System.out.println("Test case End - {{testPostWithDynamicPayload}}");
		
	}
	
}
