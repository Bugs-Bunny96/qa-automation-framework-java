package org.example.steps.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.example.api.ApiClient;
import org.example.context.ScenarioContext;
import org.example.models.AuthRequest;
import org.hamcrest.Matcher;
import org.hamcrest.MatcherAssert;

import java.util.Map;

import static org.example.api.ApiPaths.ACCOUNTS_PATH;
import static org.example.api.ApiPaths.LOGIN_PATH;
import static org.example.enums.ContextKey.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.text.MatchesPattern.matchesPattern;

public class LoginLogoutApiSteps {

    private final ScenarioContext scenarioContext;
    private final ApiClient apiClient;

    public LoginLogoutApiSteps(ScenarioContext scenarioContext, ApiClient apiClient) {
        this.scenarioContext = scenarioContext;
        this.apiClient = apiClient;
    }

    private Matcher<String> parseMatcher(String expression) {
        expression = expression.trim();

        if (expression.startsWith("isEqualTo")) {
            String expected = extractArgument(expression);
            return equalTo(expected);
        } else if (expression.startsWith("contains")) {
            String expected = extractArgument(expression);
            return containsString(expected);
        } else if (expression.startsWith("not")) {
            String expected = extractArgument(expression);
            return not(equalTo(expected));
        } else if (expression.startsWith("matchesRegex")) {
            String expected = extractArgument(expression);
            return matchesRegex(expected);
        } else if (expression.startsWith("doesNotExist")) {
            return (Matcher<String>) (Matcher<?>) nullValue();
        } else {
            throw new IllegalArgumentException("Unsupported matcher: " + expression);
        }
    }

    private String extractArgument(String expr) {
        int start = expr.indexOf('(') + 1;
        int end = expr.lastIndexOf(')');
        String arg = expr.substring(start, end).trim();
        return arg.replace("'", "");
    }

    private Response requireResp() {
        return scenarioContext.require(API_RESPONSE, Response.class);
    }

    @Given("there is a login request with the following details:")
    public void postRequestForLoginEndpointIsSentWith(DataTable table) {
        Map<String, String> map = table.asMap(String.class, String.class);
        ObjectMapper objectMapper = new ObjectMapper();
        AuthRequest authRequest = objectMapper.convertValue(map, AuthRequest.class);
        scenarioContext.put(API_REQUEST, authRequest);
    }

    @When("the login request is sent")
    public void theLoginRequestIsSent() {
        AuthRequest authRequest = scenarioContext.require(API_REQUEST, AuthRequest.class);
        Response response = apiClient.post(LOGIN_PATH, authRequest);
        scenarioContext.put(API_RESPONSE, response);
    }

    @Then("response status code is {int}")
    public void response_status_code_is(int expected) {
        Response response = scenarioContext.require(API_RESPONSE, Response.class);
        apiClient.assertStatus(response, expected);
    }

    @Then("response header {string} contains {string}")
    public void responseHeaderContains(String headerName, String expectedSubstring) {
        Response resp = requireResp();
        String headerValue = resp.getHeader(headerName);
        assertThat("Header '" + headerName + "' must be present", headerValue, notNullValue());
        assertThat(headerValue, containsString(expectedSubstring));
    }

    @Then("response body matches JSON schema {string}")
    public void responseBodyMatchesSchema(String schemaFileName) {
        Response resp = requireResp();
        resp.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/" + schemaFileName));
    }

    @Then("field {string} is a non-empty string")
    public void fieldIsNonEmptyString(String jsonPath) {
        Response resp = requireResp();
        resp.then().body(jsonPath, allOf(instanceOf(String.class), not(blankOrNullString())));
    }

    @Then("save field {string} as auth token for subsequent requests")
    public void saveFieldAsAuthToken(String jsonPath) {
        Response resp = requireResp();
        String token = resp.jsonPath().getString(jsonPath);
        assertThat("Auth token must be a non-empty string",
                token, allOf(notNullValue(), not(blankOrNullString())));
        scenarioContext.put(AUTH_TOKEN, token);
    }

    @When("POST request for 'logout' endpoint")
    @When("POST request for 'logout' endpoint with bearer auth token")
    public void postRequestForLogoutEndpointWithBearerAuthToken() {
        String token = scenarioContext.require(AUTH_TOKEN, String.class);
        Response response = apiClient.logout(token);
        scenarioContext.put(API_RESPONSE, response);

        // Thread.sleep was added to avoid token getting blacklisted
        try {
            Thread.sleep(1100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @When("GET request for 'accounts' endpoint with bearer auth token")
    public void getRequestForAccountsEndpointWithBearerAuthToken() {
        String token = scenarioContext.require(AUTH_TOKEN, String.class);
        Response resp = apiClient.getWithBearer(ACCOUNTS_PATH, token);
        scenarioContext.put(API_RESPONSE, resp);
    }

    @Then("response body is empty")
    public void responseBodyIsEmpty() {
        Response resp = requireResp();
        String body = resp.getBody() == null ? null : resp.getBody().asString();
        assertThat("Expected empty response body", body, anyOf(nullValue(), matchesPattern("^\\s*$")));
    }

    @Then("response body equals {string}")
    public void responseBodyEquals(String expected) {
        Response resp = requireResp();
        String body = resp.getBody() == null ? "" : resp.getBody().asString();
        assertThat(body.trim(), equalTo(expected));
    }

    @Then("response header {string} contains {string} if present")
    public void responseHeaderContainsIfPresent(String headerName, String expectedSubstring) {
        Response resp = requireResp();
        String headerValue = resp.getHeader(headerName);
        if (headerValue != null && !headerValue.isBlank()) {
            assertThat(headerValue, containsString(expectedSubstring));
        }
    }

    @Then("the response JSON matches:")
    public void theResponseJsonMatches(DataTable dataTable) {
        String responseBody = scenarioContext.require(API_RESPONSE, Response.class).getBody().asString();
        JsonPath jsonPath = new JsonPath(responseBody);

        Map<String, String> expectedErrors = dataTable.asMap(String.class, String.class);

        for (Map.Entry<String, String> entry : expectedErrors.entrySet()) {
            String jsonPathExpr = entry.getKey();
            String matcherExpr = entry.getValue();

            String actualValue = jsonPath.getString(jsonPathExpr);
            Matcher<String> matcher = parseMatcher(matcherExpr);

            MatcherAssert.assertThat(
                    String.format("Validation failed for JSONPath '%s' (value: '%s')", jsonPathExpr, actualValue),
                    actualValue,
                    matcher);
        }
    }
}