package tests;

import org.testng.annotations.Test;

import client.ApiClient;
import io.restassured.response.Response;
import utils.ResponseValidator;

public class CreatePostTest extends BaseTest{

	
	
	@Test(description = "Verify usercan create a new post")
	public void shouldCreatePost() {
		
		//Given: Valid post payload as a string
		String payload = "{\r\n"
				+ "  \"userId\": 1,\r\n"
				+ "  \"id\": 1,\r\n"
				+ "  \"title\": \"Title\",\r\n"
				+ "  \"body\": \"Body\"\r\n"
				+ "}";
		//when: call post - /posts
		Response response = ApiClient.post("/posts", payload, null);
		//then: validate status
		ResponseValidator.validateStatusCode(response, 201);
		
	}
	
	
	
}
