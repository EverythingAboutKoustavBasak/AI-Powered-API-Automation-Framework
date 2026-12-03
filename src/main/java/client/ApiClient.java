package client;

import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import utils.RequestBuider;

public class ApiClient {

	// Private helper method to create RequestSpecification
//    private static RequestSpecification getRequestSpec() {
//
//        return RestAssured.given()
//                .baseUri(ConfigManager.getInstance().getBaseURL())
//                .contentType(ContentType.JSON)
//                .accept(ContentType.JSON);
//    }

	// GET Request
//    public static Response get(String endpoint) {
//
//        return getRequestSpec()
//                .when()
//                .get(endpoint)
//                .then()
//                .extract()
//                .response();
//    }
//
//    // GET Request with Path Parameter
//    public static Response get(String endpoint, int id) {
//
//        return getRequestSpec()
//                .pathParam("id", id)
//                .when()
//                .get(endpoint + "/{id}")
//                .then()
//                .extract()
//                .response();
//    }
//
//    // POST Request
//    public static Response post(String endpoint, Object payload) {
//
//        return getRequestSpec()
//                .body(payload)
//                .when()
//                .post(endpoint)
//                .then()
//                .extract()
//                .response();
//    }
//
//    // PUT Request
//    public static Response put(String endpoint, Object payload, int id) {
//
//        return getRequestSpec()
//                .pathParam("id", id)
//                .body(payload)
//                .when()
//                .put(endpoint + "/{id}")
//                .then()
//                .extract()
//                .response();
//    }
//
//    // PATCH Request
//    public static Response patch(String endpoint, Object payload, int id) {
//
//        return getRequestSpec()
//                .pathParam("id", id)
//                .body(payload)
//                .when()
//                .patch(endpoint + "/{id}")
//                .then()
//                .extract()
//                .response();
//    }
//
//    // DELETE Request
//    public static Response delete(String endpoint, int id) {
//
//        return getRequestSpec()
//                .pathParam("id", id)
//                .when()
//                .delete(endpoint + "/{id}")
//                .then()
//                .extract()
//                .response();
//    }


	
	//	updated code after the request builder layer

	private static final Logger logger = LogManager.getLogger(ApiClient.class);
	
	@Step("Send GET request to endpoint: {endpoint}")
	public static Response get(String endpoint, Map<String, Object> queryParams) {

		logger.info("Preparing GET request for endpoint {}", endpoint);
//		logger.info("Query parameter for the GET request {}", queryParams);
		RequestSpecification request = RequestBuider.createRequest();
		RequestBuider.withQueryParams(request, queryParams);
		
		Allure.parameter("Endpoint", endpoint);
		Allure.parameter("Query Params", queryParams);
		
		
		Response response =  request.when().get(endpoint).then().extract().response();
		logger.info("Response Status {}", response.getStatusCode());
		logger.info("Response Body {}", response.asPrettyString());
		
		Allure.parameter("Response Status", response.getStatusCode());
		Allure.parameter("Response Body", response.asPrettyString());

		return response;
	}

	@Step("Send POST request to endpoint: {endpoint}")
	public static Response post(String endpoint, String payload, Map<String, String> headers) {
		
		logger.info("Preparing POST request for endpoint {}", endpoint);
//		logger.info("Payload for the POST request {}", payload);
//		logger.info("Header for the POST request {}", headers);
		RequestSpecification request = RequestBuider.createRequest();
		RequestBuider.withPayload(request, payload);
		RequestBuider.withHeaders(request, headers);

		Allure.parameter("Endpoint", endpoint);
		Allure.parameter("POST Request Payload", payload);
		Allure.parameter("POST Request Headers", headers);
		
		Response response = request.when().post(endpoint).then().extract().response();
		logger.info("Response Status {}", response.getStatusCode());
		logger.info("Response Body {}", response.asPrettyString());
		
		Allure.parameter("Response Status", response.getStatusCode());
		Allure.parameter("Response Body", response.asPrettyString());

		return response;

	}

	@Step("Send PUT request to endpoint: {endpoint}")
	public static Response put(String endpoint, int id, String payload) {
		logger.info("Preparing PUT request for: {}/{}", endpoint,id);
//		logger.info("Payload for the PUT request {}", payload);
		RequestSpecification request = RequestBuider.createRequest();
		RequestBuider.withPayload(request, payload);

		Allure.parameter("Endpoint", endpoint);
		Allure.parameter("PUT Request Payload", payload);
		Allure.parameter("PUT Request ReqID", id);
		
		Response response = request.when().put(endpoint + "/" + id).then().extract().response();
		logger.info("Response Status {}", response.getStatusCode());
		logger.info("Response Body {}", response.asPrettyString());
		
		Allure.parameter("Response Status", response.getStatusCode());
		Allure.parameter("Response Body", response.asPrettyString());

		
		return response; 
	}

	// DELETE Request
	@Step("Send DELETE request to endpoint: {endpoint}")
	public static Response delete(String endpoint, int id) {
		logger.info("Preparing Delete request for: {}/{}", endpoint,id);
		RequestSpecification request = RequestBuider.createRequest();
	
		Allure.parameter("Endpoint", endpoint);
		Allure.parameter("DELETE Request ReqID", id);
		
		
		Response response = request.when().delete(endpoint + "/"+id).then().extract().response();
		logger.info("Response Status {}", response.getStatusCode());
		logger.info("Response Body {}", response.asPrettyString());
		
		Allure.parameter("Response Status", response.getStatusCode());
		Allure.parameter("Response Body", response.asPrettyString());

		return response;
	}

}
