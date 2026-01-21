package org.example.steps.api;


import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.example.api.ApiClient;
import org.example.context.ScenarioContext;
import org.example.enums.ContextKey;
import org.example.models.CustomerAuthRequest;

import java.util.Map;

import static org.example.api.ApiPaths.CUSTOMER_LOGIN_PATH;
import static org.example.enums.ContextKey.API_REQUEST;

public class CustomerLoginLogoutApiSteps {

    private final ScenarioContext scenarioContext;
    private final ApiClient apiClient;
    private final ObjectMapper objectMapper;

    public CustomerLoginLogoutApiSteps(ScenarioContext scenarioContext, ApiClient apiClient) {
        this.scenarioContext = scenarioContext;
        this.apiClient = apiClient;
        this.objectMapper = new ObjectMapper();
    }

    @Given("there is a customer login request with the following details:")
    public void thereIsACustomerLoginRequestWithTheFollowingDetails(DataTable table) {
        Map<String, String> map = table.asMap(String.class, String.class);
        CustomerAuthRequest customerAuthRequest = objectMapper.convertValue(map, CustomerAuthRequest.class);
        scenarioContext.put(API_REQUEST, customerAuthRequest);
    }

    @When("the customer login request is sent")
    public void theCustomerLoginRequestIsSent() {
        CustomerAuthRequest request = scenarioContext.require(API_REQUEST, CustomerAuthRequest.class);
        Response response = apiClient.post(CUSTOMER_LOGIN_PATH, request);
        scenarioContext.put(ContextKey.API_RESPONSE, response);
    }
}
