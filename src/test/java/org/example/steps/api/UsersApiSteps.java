package org.example.steps.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.example.DB.User;
import org.example.DB.UserRepository;
import org.example.api.ApiClient;
import org.example.context.ScenarioContext;
import org.example.enums.Role;
import org.example.models.AuthRequest;
import org.example.models.CreateAdminOrBankUserRequest;

import java.util.*;

import static org.example.api.ApiPaths.*;
import static org.example.enums.ContextKey.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class UsersApiSteps {

    private final ScenarioContext scenarioContext;
    private final ApiClient apiClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final UserRepository userRepository;

    public UsersApiSteps(ScenarioContext scenarioContext, ApiClient apiClient, UserRepository userRepository) {
        this.scenarioContext = scenarioContext;
        this.apiClient = apiClient;
        this.userRepository = userRepository;
    }

    private static boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }

    private String normalizeTestValue(String value) {
        if (value == null) return null;
        return value.replace("<SPACE>", " ");
    }

    private String normalizeAndReplaceTokens(String value) {
        return normalizeTestValue(replaceUuidToken(value));
    }

    private static UUID parseUuidOrNull(String value) {
        if (!notBlank(value)) return null;
        return UUID.fromString(value);
    }

    public static String replaceUuidToken(String value) {
        if (value == null) return null;
        return value.replace("{uuid}", UUID.randomUUID().toString());
    }

    @Given("auth token is generated with valid credentials:")
    public void authTokenIsGeneratedUsing(DataTable table) {
        Map<String, String> map = table.asMap(String.class, String.class);
        AuthRequest authRequest = objectMapper.convertValue(map, AuthRequest.class);

        Response resp = apiClient.post(LOGIN_PATH, authRequest);
        apiClient.assertStatus(resp, 200);

        String token = resp.jsonPath().getString("token");
        assertThat("Auth token must be a non-empty string",
                token, allOf(instanceOf(String.class), not(blankOrNullString())));

        scenarioContext.put(AUTH_TOKEN, token);
    }

    @When("a GET request is sent for the 'user-roles' endpoint without bearer auth token")
    public void aGetRequestIsSEntForTheUserRolesEndpointWithoutBearerAuthToken() {
        Response response = apiClient.get(USER_ROLES_PATH);
        scenarioContext.put(API_RESPONSE, response);
    }

    @When("a GET request is sent for the 'user-roles' endpoint")
    public void aGetRequestIsSentForTheUserRolesEndpoint() {
        String token = scenarioContext.require(AUTH_TOKEN, String.class);
        Response response = apiClient.getWithBearer(USER_ROLES_PATH, token);
        scenarioContext.put(API_RESPONSE, response);
    }

    @When("a GET request is sent for the 'banks' endpoint without bearer auth token")
    public void aGetRequestIsSentForTheBanksEndpointWithoutBearerAuthToken() {
        Response response = apiClient.get(BANKS_PATH);
        scenarioContext.put(API_RESPONSE, response);
    }

    @When("a GET request is sent for the 'banks' endpoint")
    public void aGetRequestIsSentForTheBanksEndpoint() {
        String token = scenarioContext.require(AUTH_TOKEN, String.class);
        Response response = apiClient.getWithBearer(BANKS_PATH, token);
        scenarioContext.put(API_RESPONSE, response);
    }

    @When("a POST request is sent for the 'users' endpoint")
    public void aPostRequestIsSentForTheUsersEndpoint(DataTable table) {
        Map<String, String> map = table.asMap(String.class, String.class);

        String rawEmail = map.getOrDefault("email", map.get("Email"));
        String email = normalizeAndReplaceTokens(rawEmail);
        if (notBlank(email)) {
            scenarioContext.put(GENERATED_EMAIL, email);
        }

        String bankIdStr = normalizeTestValue(map.get("bankId"));
        String userName = normalizeTestValue(map.get("userName"));
        String roleStr = normalizeTestValue(map.get("role"));
        String region = normalizeTestValue(map.get("region"));
        String phoneNumber = normalizeTestValue(map.get("phoneNumber"));
        String password = normalizeTestValue(map.get("password"));
        String repeatPassword = normalizeTestValue(map.get("repeatPassword"));

        CreateAdminOrBankUserRequest createUserRequest = new CreateAdminOrBankUserRequest();

        if (notBlank(bankIdStr)) {
            createUserRequest.setBankId(parseUuidOrNull(bankIdStr));
        }

        if (notBlank(userName)) {
            createUserRequest.setUserName(userName);
        }

        if (notBlank(roleStr)) {
            createUserRequest.setRole(Role.valueOf(roleStr));
        }

        if (region == null) {
            region = "";
        } else {
            region = normalizeTestValue(region);
        }
        createUserRequest.setRegion(region);

        if (phoneNumber == null) {
            phoneNumber = "";
        } else {
            phoneNumber = normalizeTestValue(phoneNumber);
        }
        createUserRequest.setPhoneNumber(phoneNumber);

        if (notBlank(email)) {
            createUserRequest.setEmail(email);
        }

        if (notBlank(password)) {
            createUserRequest.setPassword(password);
        }

        if (notBlank(repeatPassword)) {
            createUserRequest.setRepeatPassword(repeatPassword);
        }

        String token = scenarioContext.require(AUTH_TOKEN, String.class);
        Response response = apiClient.postWithBearer(USERS_PATH, createUserRequest, token);
        scenarioContext.put(API_RESPONSE, response);
    }

    @When("a POST request is sent for the 'users' endpoint without bearer auth token")
    public void aPostRequestIsSentForTheUsersEndpointWithoutBearerAuthToken(DataTable table) {
        Map<String, String> map = table.asMap(String.class, String.class);

        CreateAdminOrBankUserRequest createUserRequest = objectMapper.convertValue(map, CreateAdminOrBankUserRequest.class);
        String email = replaceUuidToken(map.get("email"));
        createUserRequest.setEmail(email);

        Response response = apiClient.post(USERS_PATH, createUserRequest);
        scenarioContext.put(API_RESPONSE, response);
    }

    @And("response body is a non-empty JSON array")
    public void responseBodyIsANonEmptyJSONArray() {
        Response resp = scenarioContext.require(API_RESPONSE, Response.class);
        String body = resp.getBody().asString();

        List<?> array;
        try {
            array = objectMapper.readValue(body, List.class);
        } catch (Exception e) {
            throw new AssertionError("The response is not a valid JSON array.", e);
        }

        assertThat("The response is not a JSON array.", array, is(notNullValue()));
        assertThat("The JSON array is empty.", array, hasSize(greaterThan(0)));
    }

    @And("response body does not contain:")
    public void responseBodyDoesNotContain(DataTable table) throws Exception {
        Response response = scenarioContext.require(API_RESPONSE, Response.class);

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.getBody().asString());

        List<String> fields = table.asList(String.class);
        List<String> offendingFields = new ArrayList<>();

        for (String field : fields) {
            if (!root.findValues(field).isEmpty()) {
                offendingFields.add(field);
            }
        }

        assertThat("Response contains forbidden fields: " + String.join(", ", offendingFields),
                offendingFields.isEmpty(), is(true));
    }

    @And("the user with this 'Id' is saved in the database")
    public void theUserWithThisIdIsSavedInTheDatabase() {
        Response response = scenarioContext.get(API_RESPONSE, Response.class);
        assertThat("API response must be stored in scenarioContext", response, is(notNullValue()));

        String idString = response.jsonPath().getString("userId");
        assertThat("Response must contain field 'id'", idString, is(not(emptyOrNullString())));

        UUID userId = UUID.fromString(idString);
        Optional<User> userOpt = userRepository.findById(userId);
        assertThat("User with id " + userId + " must exist in DB",
                userOpt.isPresent(), is(true));
    }

}
