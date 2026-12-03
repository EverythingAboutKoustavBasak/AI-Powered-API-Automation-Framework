package tests;

import java.util.HashMap;
import java.util.Map;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import client.ApiClient;
import io.restassured.response.Response;
import utils.ResponseValidator;

public class GetPostsDataProviderTest extends BaseTest{
	
	
	//data provider creation
	@DataProvider(name = "userIdDataProvider")
	private Object[][] userIdData(){
		return new Object[][] {
			{1},
			{2},
			{3}
		};
	}
	
	
	@Test(
			groups = {"regression"},
			description = "Verify user can fetch posts by userId",
			dataProvider = "userIdDataProvider"
			)
	public void shouldFetchPostsForMultipleUsers(int userId) {
		
		//Given: Query param
		Map<String, Object> queryParam = new HashMap<String, Object>();
		queryParam.put("userId", userId);
		
		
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
