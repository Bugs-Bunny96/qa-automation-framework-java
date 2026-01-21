package org.example.steps.api;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.example.DB.Transaction;
import org.example.DB.TransactionRepository;
import org.example.api.ApiClient;
import org.example.context.ScenarioContext;
import org.example.models.CustomerLoginRequest;
import org.example.models.TransferMoneyRequest;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.example.api.ApiPaths.CUSTOMER_LOGIN_PATH;
import static org.example.api.ApiPaths.TRANSACTIONS_PATH;
import static org.example.enums.ContextKey.API_RESPONSE;
import static org.example.enums.ContextKey.AUTH_TOKEN;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TransferMoneyApiSteps {

    private final ScenarioContext scenarioContext;
    private final ApiClient apiClient;
    private final TransactionRepository transactionRepository;

    public TransferMoneyApiSteps(ScenarioContext scenarioContext, ApiClient apiClient, TransactionRepository transactionRepository) {
        this.scenarioContext = scenarioContext;
        this.transactionRepository = transactionRepository;
        this.apiClient = apiClient;
    }

    @Given("customer auth token is generated with valid credentials:")
    public void customerAuthTokenIsGeneratedWithValidCredentials(DataTable table) {
        Map<String, String> map = table.asMap(String.class, String.class);
        CustomerLoginRequest customerLoginRequest = new CustomerLoginRequest(
                map.get("accountName"), map.get("accountNumber"), map.get("routingNumber"));

        Response resp = apiClient.post(CUSTOMER_LOGIN_PATH, customerLoginRequest);
        apiClient.assertStatus(resp, 200);

        String token = resp.jsonPath().getString("token");
        assertThat("Auth token must be a non-empty string",
                token, allOf(notNullValue(), instanceOf(String.class), not(blankOrNullString())));

        scenarioContext.put(API_RESPONSE, resp);
        scenarioContext.put(AUTH_TOKEN, token);
    }

    @When("POST request for 'transfer' endpoint with bearer auth token")
    public void postRequestForTransferEndpointWithBearerAuthToken(DataTable table) {
        Map<String, String> map = table.asMap(String.class, String.class);

        String payeeName = normalizeTestValue(map.get("payeeName"));
        String payeeAccountNumber = normalizeTestValue(map.get("payeeAccountNumber"));
        String payeeRoutingNumber = normalizeTestValue(map.get("payeeRoutingNumber"));
        String transactionAmount = map.get("transactionAmount");
        String payerName = normalizeTestValue(map.get("payerName"));
        String payerAccountNumber = normalizeTestValue(map.get("payerAccountNumber"));
        String payerRoutingNumber = normalizeTestValue(map.get("payerRoutingNumber"));
        String transactionDate = normalizeTestValue(map.get("transactionDate"));
        String status = normalizeTestValue(map.get("status"));

        TransferMoneyRequest transferMoneyRequest = new TransferMoneyRequest();

        if (notBlank(payeeName)) {
            transferMoneyRequest.setPayeeName(payeeName);
        }

        if (notBlank(payeeAccountNumber)) {
            transferMoneyRequest.setPayeeAccountNumber(payeeAccountNumber);
        }


        if (notBlank(payeeRoutingNumber)) {
            transferMoneyRequest.setPayeeRoutingNumber(payeeRoutingNumber);
        }

        transferMoneyRequest.setTransactionAmount(Double.parseDouble(transactionAmount));

        if (notBlank(payerName)) {
            transferMoneyRequest.setPayerName(payerName);
        }

        if (notBlank(payerAccountNumber)) {
            transferMoneyRequest.setPayerAccountNumber(payerAccountNumber);
        }

        if (notBlank(payerRoutingNumber)) {
            transferMoneyRequest.setPayerRoutingNumber(payerRoutingNumber);
        }

        if (notBlank(transactionDate)) {
            transferMoneyRequest.setTransactionDate(transactionDate);
        }

        if (notBlank(status)) {
            transferMoneyRequest.setStatus(status);
        }

        String token = scenarioContext.require(AUTH_TOKEN, String.class);
        Response response = apiClient.postWithBearer(TRANSACTIONS_PATH, transferMoneyRequest, token);
        scenarioContext.put(API_RESPONSE, response);
    }

    private String normalizeTestValue(String value) {
        if (value == null) return null;

        String result = value;
        result = result.replace("<SPACE>", " ");

        if (result.contains("<CurrentDate>")) {
            String currentDate = LocalDate
                    .now(ZoneOffset.UTC)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            result = result.replace("<CurrentDate>", currentDate);
        }

        return result;
    }


    private static boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }

    @When("POST request for 'transfer' endpoint without bearer auth token")
    public void postRequestForTransferEndpointWithoutBearerAuthToken(DataTable table) {
        Map<String, String> map = table.asMap(String.class, String.class);

        Response previousResponse = scenarioContext.require(API_RESPONSE, Response.class);
        String body = previousResponse.getBody().asString();

        JsonPath json = new JsonPath(body);

        String payerName = json.getString("payerName");
        String payerAccountNumber = json.getString("payerAccountNumber");
        String payerRoutingNumber = json.getString("payerRoutingNumber");
        String transactionAmount = map.get("transactionAmount");
        String payeeName = map.get("payeeName");
        String payeeAccountNumber = map.get("payeeAccountNumber");
        String payeeRoutingNumber = map.get("payeeRoutingNumber");
        String transactionDate = normalizeTestValue(map.get("transactionDate"));
        String status = normalizeTestValue(map.get("status"));

        TransferMoneyRequest transferMoneyRequest = new TransferMoneyRequest();

        transferMoneyRequest.setPayerName(payerName);
        transferMoneyRequest.setPayerAccountNumber(payerAccountNumber);
        transferMoneyRequest.setPayerRoutingNumber(payerRoutingNumber);
        transferMoneyRequest.setTransactionAmount(Double.parseDouble(transactionAmount));
        transferMoneyRequest.setPayeeName(payeeName);
        transferMoneyRequest.setPayeeAccountNumber(payeeAccountNumber);
        transferMoneyRequest.setPayeeRoutingNumber(payeeRoutingNumber);
        transferMoneyRequest.setTransactionDate(transactionDate);
        transferMoneyRequest.setStatus(status);

        Response response = apiClient.post(TRANSACTIONS_PATH, transferMoneyRequest);
        scenarioContext.put(API_RESPONSE, response);
    }

    @And("the transaction with this 'Id' is saved in the database")
    public void theTransactionWithThisIdIsSavedInTheDatabase() {
        Response response = scenarioContext.get(API_RESPONSE, Response.class);
        assertThat("API response must be stored in scenarioContext", response, is(notNullValue()));

        String idString = response.jsonPath().getString("id");
        assertThat("Response must contain field 'id'", idString, is(not(emptyOrNullString())));

        UUID transactionId = UUID.fromString(idString);
        Optional<Transaction> transactionExists = transactionRepository.findById(transactionId);
        assertThat("Transaction with id " + transactionId + " must exist in DB",
                transactionExists.isPresent(), is(true));
    }

}
