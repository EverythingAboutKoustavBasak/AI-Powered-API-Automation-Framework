package utils;

import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import client.ApiClient;
import config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;

public class RequestBuider {
	
	private static final Logger logger = LogManager.getLogger(RequestBuider.class);
	
	/*
	 * Builds a base request specification - 
	 * initialized rest assured with base uri and applies common header
	 */
	public static RequestSpecification createRequest() {
		RestAssured.baseURI = ConfigManager.getInstance().getBaseURL();
		logger.info("Initializing request with Base URI {}", RestAssured.baseURI);
		return RestAssured.given().header("Content-Type", "application/json");
	}
	
	/*
	 * Adds custom headers to the request
	 * used for auth header, custom header 
	 * 
	 */
	public static RequestSpecification withHeaders(RequestSpecification request, Map<String,String> headers) {
		
		if(headers!=null && !headers.isEmpty()) {
			logger.info("Adding headers: {}", headers);
			request.headers(headers);
			
			
		}
		return request;
	}
	
	/*
	 * Adds query param dynamically
	 * example - ?userId=1 
	 * 
	 */
	public static RequestSpecification withQueryParams(RequestSpecification request, Map<String,Object> queryParams) {
		if(queryParams!=null && !queryParams.isEmpty()) {
			logger.info("Adding query parameters: {}", queryParams);
			request.queryParams(queryParams);
		}
		
		return request;
	}
	
	/*
	 * Adds payload dynamically
	 * 
	 */
	
	public static RequestSpecification withPayload(RequestSpecification request, String payload) {
		if(payload!=null && !payload.isEmpty()) {
			logger.info("Adding payload {}", payload);
			request.body(payload);
		}
		
		return request;
	}
	
	
 
}
