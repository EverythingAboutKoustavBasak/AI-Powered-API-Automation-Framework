package listeners;

import java.io.ByteArrayInputStream;

import org.apache.logging.log4j.ThreadContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import io.qameta.allure.Allure;

public class AllureTestListener implements ITestListener{

	@Override
	public void onTestStart(ITestResult result) {
		String correlationId = ThreadContext.get("correlationId");
		
		Allure.addAttachment("Test Case Class Name", result.getInstanceName());
		Allure.addAttachment("Test Case Method name", result.getMethod().getMethodName());
		Allure.addAttachment("Test Case Descriptions", result.getMethod().getDescription());


	    if (correlationId != null) {
	        Allure.parameter("Correlation Id", correlationId);
	    }
	 
	}
	
	@Override
	public void onTestFailure(ITestResult result) {

		
//	    String correlationId = ThreadContext.get("correlationId");
//
//	    if (correlationId != null) {
//	    	Allure.addAttachment("Correlation ID",correlationId);
//	    }

	    if (result.getThrowable() != null) {
	        Allure.addAttachment("Fail Reason",
	                result.getThrowable().toString());
	    }
	}
	
	@Override
	public void onTestSkipped(ITestResult result) {

//	    String correlationId = ThreadContext.get("correlationId");
//
//	    if (correlationId != null) {
//	    	Allure.addAttachment("Correlation ID",correlationId);
//	    }

	    if (result.getThrowable() != null) {
	        Allure.addAttachment("Skip Reason",
	                result.getThrowable().toString());
	    }
	}
}
