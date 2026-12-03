package tests;

import org.testng.annotations.Test;

import client.ApiClient;
import io.restassured.response.Response;
import utils.ResponseValidator;

public class UpdateDeletePostsTest extends BaseTest{
	
	@Test(description = "Verify user can update a pot")
	public void shouldUpdatePost() {
		//given
		String payload = "{\r\n"
				+ "  \"userId\": 1,\r\n"
				+ "  \"id\": 1,\r\n"
				+ "  \"title\": \"Title\",\r\n"
				+ "  \"body\": \"Body\"\r\n"
				+ "}";
		//when
		Response response = ApiClient.put("/posts", 1, payload);
		//then
	    ResponseValidator.validateStatusCode(response, 200);

	}
	
	@Test(description = "Verify user can delete a post")
	public void shouldDeletePost() {
		//given
		//when
		Response res = ApiClient.delete("/posts", 1);
		//then
		ResponseValidator.validateStatusCode(res, 200);
	}
	
	
	
}
