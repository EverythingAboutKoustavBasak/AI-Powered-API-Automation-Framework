package tests;

import java.util.HashMap;
import java.util.Map;

import org.testng.annotations.Test;

import client.ApiClient;
import io.restassured.response.Response;
import utils.ResponseValidator;

public class GetPostsTest extends BaseTest {
	
	@Test(
			groups = {"smoke", "regression"},
			description = "Verify user can fetch posts by userId"
			)
	public void shouldFetchPostsByUserId() {
		
		//Given: Query param
		Map<String, Object> queryParam = new HashMap<String, Object>();
		queryParam.put("userId", 1);
		
		
		//When: call get /posts?userId=1
		Response response = ApiClient.get("/posts", queryParam);
		
		//Then:validate status code, response body (1st element)
		
		//validate status code
		ResponseValidator.validateStatusCode(response, 200);
		
		//validate user id filed
		Map<String, Object> exepectedBody = new HashMap<String, Object>();
		exepectedBody.put("[0].userId", 1);
		ResponseValidator.validateBodyFields(response, exepectedBody);
		
	}

}
