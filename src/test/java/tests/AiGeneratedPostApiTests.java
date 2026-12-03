package tests;

import java.util.HashMap;
import java.util.Map;

import org.testng.annotations.Test;

import client.ApiClient;
import io.restassured.response.Response;
import utils.ResponseValidator;

public class AiGeneratedPostApiTests extends BaseTest {

    private final ApiClient apiClient = new ApiClient();
    private final ResponseValidator responseValidator = new ResponseValidator();
    private final String endpoint = "/posts";

    @Test(description = "Verify successful creation of a post with valid payload and headers")
    public void testCreatePostPositive() {
        String payload = "{\"title\": \"AI Ready Framework\", \"body\": \"Dynamic Payload Test\", \"userId\": 1}";
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");

        Response response = apiClient.post(endpoint, payload, headers);

        responseValidator.validateStatusCode(response, 201);

        Map<String, String> expectedHeaders = new HashMap<>();
        expectedHeaders.put("Content-Type", "application/json; charset=utf-8");
        responseValidator.validateHeaders(response, expectedHeaders);

        Map<String, Object> expectedFields = new HashMap<>();
        expectedFields.put("title", "AI Ready Framework");
        expectedFields.put("body", "Dynamic Payload Test");
        expectedFields.put("userId", 1);
        responseValidator.validateBodyFields(response, expectedFields);
    }

    @Test(description = "Verify post creation fails or handles correctly when request payload is empty")
    public void testCreatePostNegativeEmptyPayload() {
        String payload = "{}";
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");

        Response response = apiClient.post(endpoint, payload, headers);

        responseValidator.validateStatusCode(response, 400);
    }

    @Test(description = "Verify post creation handles null headers gracefully")
    public void testCreatePostCornerCaseNullHeaders() {
        String payload = "{\"title\": \"AI Ready Framework\", \"body\": \"Dynamic Payload Test\", \"userId\": 1}";

        Response response = apiClient.post(endpoint, payload, null);

        responseValidator.validateStatusCode(response, 201);
    }

    @Test(description = "Verify post creation handles malformed JSON payload as negative case")
    public void testCreatePostNegativeMalformedJson() {
        String payload = "{\"title\": \"AI Ready Framework\", \"body\": \"Dynamic Payload Test\", \"userId\": 1";
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");

        Response response = apiClient.post(endpoint, payload, headers);

        responseValidator.validateStatusCode(response, 400);
    }

    @Test(description = "Verify post creation with extra unexpected fields in payload as corner case")
    public void testCreatePostCornerCaseExtraFields() {
        String payload = "{\"title\": \"AI Ready Framework\", \"body\": \"Dynamic Payload Test\", \"userId\": 1, \"extraField\": \"notAllowed\"}";
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");

        Response response = apiClient.post(endpoint, payload, headers);

        responseValidator.validateStatusCode(response, 201);
    }
}