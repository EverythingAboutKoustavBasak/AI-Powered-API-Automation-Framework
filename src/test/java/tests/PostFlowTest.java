package tests;

import org.testng.annotations.Test;

import client.ApiClient;
import io.restassured.response.Response;
import utils.ResponseValidator;

public class PostFlowTest extends BaseTest{
	
	private static final int postId = 1;
	
	@Test(groups = {"flow"})
	public void createPost() {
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
	
	@Test(
			description = "Verify user can update a post",
			groups = {"flow"},
			dependsOnMethods = {"createPost"}
			
			)
	public void updatePost() {
		//given
		String payload = "{\r\n"
				+ "  \"userId\": 1,\r\n"
				+ "  \"id\": 1,\r\n"
				+ "  \"title\": \"updated Title\",\r\n"
				+ "  \"body\": \"updated Body\"\r\n"
				+ "}";
		//when
		Response response = ApiClient.put("/posts", postId, payload);
		//then
	    ResponseValidator.validateStatusCode(response, 200);

	}

}
