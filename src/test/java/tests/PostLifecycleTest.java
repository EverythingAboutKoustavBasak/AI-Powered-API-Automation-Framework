package tests;

import java.util.HashMap;
import java.util.Map;

import org.testng.annotations.Test;

import client.ApiClient;
import io.restassured.response.Response;
import utils.ResponseValidator;

/*
 * Chained API calls: create -> read -> update -> delete.
 * Each step takes a value (id) from the previous response with jsonPath()
 * and passes it to the next call. The whole flow runs in ONE test method, so
 * every step shares the same correlationId (BaseTest) and shows up as an
 * Allure @Step in order. Safe with parallel=methods because nothing is shared.
 *
 * NOTE: JSONPlaceholder does not store new data. POST /posts always returns
 * id 101 but that post does not exist (PUT /posts/101 -> 404). So update and
 * delete use an id taken from a GET response. On a real API you would pass
 * the id returned by create straight into update and delete.
 */
public class PostLifecycleTest extends BaseTest {

	@Test(
			groups = {"regression"},
			description = "Verify chained flow: create -> read -> update -> delete a post"
			)
	public void shouldRunPostLifecycle() {

		// 0. LOGIN (not available on JSONPlaceholder) - on a real API:
		// Response login = ApiClient.post("/auth/login", "{\"username\":\"u\",\"password\":\"p\"}", null);
		// ResponseValidator.validateStatusCode(login, 200);
		// String token = login.jsonPath().getString("token");
		// Map<String, String> authHeaders = Map.of("Authorization", "Bearer " + token);

		// 1. CREATE - POST /posts and extract the new id
		String createPayload = "{\"title\":\"Lifecycle Post\",\"body\":\"Created by chain test\",\"userId\":1}";
		Response createResponse = ApiClient.post("/posts", createPayload, null);
		ResponseValidator.validateStatusCode(createResponse, 201);

		Map<String, Object> expectedCreate = new HashMap<String, Object>();
		expectedCreate.put("title", "Lifecycle Post");
		expectedCreate.put("userId", 1);
		ResponseValidator.validateBodyFields(createResponse, expectedCreate);

		int createdId = createResponse.jsonPath().getInt("id");
		System.out.println("Created post id: " + createdId);

		// 2. READ - GET /posts?userId=1 and extract an existing id
		//    (stands in for createdId because JSONPlaceholder does not save it)
		Map<String, Object> queryParams = new HashMap<String, Object>();
		queryParams.put("userId", 1);
		Response getResponse = ApiClient.get("/posts", queryParams);
		ResponseValidator.validateStatusCode(getResponse, 200);

		int postId = getResponse.jsonPath().getInt("[0].id");

		// 3. UPDATE - PUT /posts/{postId} using the id from the previous step
		String updatePayload = "{\"id\":" + postId + ",\"title\":\"Lifecycle Post Updated\",\"body\":\"Updated by chain test\",\"userId\":1}";
		Response updateResponse = ApiClient.put("/posts", postId, updatePayload);
		ResponseValidator.validateStatusCode(updateResponse, 200);

		Map<String, Object> expectedUpdate = new HashMap<String, Object>();
		expectedUpdate.put("id", postId);
		expectedUpdate.put("title", "Lifecycle Post Updated");
		ResponseValidator.validateBodyFields(updateResponse, expectedUpdate);

		// 4. DELETE - DELETE /posts/{postId} using the same id
		Response deleteResponse = ApiClient.delete("/posts", postId);
		ResponseValidator.validateStatusCode(deleteResponse, 200);
	}
}
