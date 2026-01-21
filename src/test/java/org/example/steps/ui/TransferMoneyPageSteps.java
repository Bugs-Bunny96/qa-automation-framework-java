package org.example.steps.ui;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import org.example.DB.Transaction;
import org.example.DB.TransactionRepository;
import org.example.context.ScenarioContext;
import org.example.pages.AccessDeniedPage;
import org.example.pages.CustomerLoginPage;
import org.example.pages.Sidebar;
import org.example.pages.TransferMoneyPage;

import java.util.*;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.example.config.ConfigManager.getInstance;
import static org.example.enums.ContextKey.INITIATE_PAYMENT_FORM_DATA;
import static org.example.enums.ContextKey.TRANSACTION_ID;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.fail;

public class TransferMoneyPageSteps {

    private final ScenarioContext scenarioContext;
    private final TransferMoneyPage transferMoneyPage;
    private final TransactionRepository transactionRepository;
    private final Sidebar sidebar;
    private final AccessDeniedPage accessDeniedPage;
    private final CustomerLoginPage customerLoginPage;

    public TransferMoneyPageSteps(ScenarioContext scenarioContext, TransactionRepository transactionRepository) {
        this.scenarioContext = scenarioContext;
        this.transferMoneyPage = new TransferMoneyPage(scenarioContext.getPage());
        this.sidebar = new Sidebar(scenarioContext.getPage());
        this.accessDeniedPage = new AccessDeniedPage(scenarioContext.getPage());
        this.transactionRepository = transactionRepository;
        this.customerLoginPage = new CustomerLoginPage(scenarioContext.getPage());
    }

    @And("user is redirected to the 'Transfer Money' page")
    public void userIsRedirectedToTheTransferMoneyPage() {
        assertThat(transferMoneyPage.isTransferMoneyPageLoaded(), is(true));
    }

    @Given("user is on the 'Transfer Money' page")
    public void userIsOnTheTransferMoneyPage() {
        transferMoneyPage.openTransferMoneyPage();
        assertThat(transferMoneyPage.isTransferMoneyPageLoaded(), is(true));
    }

    @Then("user sees the title {string} on 'Transfer Money' page")
    public void userSeesTheTitleOnTransferMoneyPage(String expectedTitle) {
        if (transferMoneyPage.getTitle().isVisible()) {
            Locator title = transferMoneyPage.getTitle();
            assertThat(title).hasText(expectedTitle, new LocatorAssertions.HasTextOptions()
                    .setTimeout(getInstance().playwrightTimeoutMs()));
        } else if (transferMoneyPage.getErrorTitle().isVisible()) {
            Locator title = transferMoneyPage.getErrorTitle();
            assertThat(title).hasText(expectedTitle, new LocatorAssertions.HasTextOptions()
                    .setTimeout(getInstance().playwrightTimeoutMs()));
        } else {
            fail("Neither error nor success title is visible on the page");
        }
    }

    @And("payer details are displayed as read-only")
    public void payerDetailsAreDisplayedAsReadOnly() {
        assertThat(transferMoneyPage.isReadOnly(transferMoneyPage.getPayerName()), is(true));
        assertThat(transferMoneyPage.isReadOnly(transferMoneyPage.getPayerAccountNumber()), is(true));
        assertThat(transferMoneyPage.isReadOnly(transferMoneyPage.getPayerRoutingNumber()), is(true));
    }

    @And("the form 'Initiate Payment' contains fields:")
    public void theFormInitiatePaymentContainsFields(DataTable table) {
        List<String> fields = table.asList(String.class);

        for (String raw : fields) {
            String fieldLabel = raw.trim();
            boolean shouldHaveAsterisk = false;

            if (fieldLabel.endsWith("*")) {
                shouldHaveAsterisk = true;
                fieldLabel = fieldLabel.substring(0, fieldLabel.length() - 1).trim();
            }

            String actualLabelText = transferMoneyPage.getLabelText(fieldLabel);

            assertThat("Label for '" + fieldLabel + "' should exist",
                    actualLabelText, containsString(fieldLabel));

            if (shouldHaveAsterisk) {
                assertThat("Label for '" + fieldLabel + "' should contain '*'",
                        actualLabelText, containsString("*"));
            } else {
                assertThat("Label for '" + fieldLabel + "' should NOT contain '*'",
                        actualLabelText, not(containsString("*")));
            }
        }
    }

    @Then("the following watermarks are shown on 'Initiate Payment' form:")
    public void theFollowingWatermarksAreShownOn(DataTable table) {
        Map<String, String> expected = table.asMap(String.class, String.class);

        for (Map.Entry<String, String> entry : expected.entrySet()) {
            String fieldLabel = entry.getKey();
            String expectedPlaceholder = entry.getValue();

            String actualPlaceholder = transferMoneyPage.getPlaceholder(fieldLabel);

            assertThat("Placeholder for field '" + fieldLabel + "'",
                    actualPlaceholder, is(expectedPlaceholder));
        }
    }

    @And("the 'Submit Transfer' button should be {string}")
    public void theSubmitTransferButtonShouldBe(String expectedState) {
        boolean expectedEnabled;

        if ("enabled".equalsIgnoreCase(expectedState)) {
            expectedEnabled = true;
        } else if ("disabled".equalsIgnoreCase(expectedState)) {
            expectedEnabled = false;
        } else {
            throw new IllegalArgumentException(
                    "Unsupported button state: '" + expectedState + "'. Expected 'enabled' or 'disabled'.");
        }

        boolean actualEnabled = transferMoneyPage.isSubmitTransferButtonEnabled();
        assertThat("Submit Transfer button state mismatch", actualEnabled, is(expectedEnabled));
    }

    @And("the 'Cancel' button should be enabled")
    public void theCancelButtonShouldBeEnabled() {
        assertThat(transferMoneyPage.isCancelButtonEnabled(), is(true));
    }

    @And("user clicks to 'Submit Transfer' button")
    public void userClickToSubmitTransferButton() {
        transferMoneyPage.submitTransferButtonClick();

        boolean anyStatusVisible = transferMoneyPage.waitForElement(transferMoneyPage.getStatusIcon());
        boolean successVisible = transferMoneyPage.getSuccessIcon().isVisible();
        boolean errorVisible = transferMoneyPage.getErrorIcon().isVisible();

        assertThat("Either success or error icon should be visible after submit",
                anyStatusVisible && (successVisible || errorVisible), is(true));
    }

    @And("user sees the error icon")
    public void userSeesTheErrorIcon() {
        assertThat(transferMoneyPage.isErrorIconVisible(), is(true));
    }

    @And("user sees the 'Review Payment Details' button")
    public void userSeesTheReviewPaymentDetailsButton() {
        assertThat(transferMoneyPage.isRetryButtonVisible(), is(true));
    }

    @And("user sees the message {string}")
    public void userSeesTheMessage(String expectedMessage) {
        if (transferMoneyPage.getErrorDescription().isVisible()) {
            String actualMessage = transferMoneyPage.errorDescriptionTextContent();
            assertThat("Error message text mismatch", actualMessage, is(expectedMessage));
        } else if (transferMoneyPage.getSuccessMessage().isVisible()) {
            String actualMessage = transferMoneyPage.successMessageTextContent();
            assertThat("Error message text mismatch", actualMessage, is(expectedMessage));
        } else {
            fail("Neither error nor success message is visible on the page");
        }
    }

    @Then("user is redirected to the 'Payment Request Failed' screen")
    public void userIsRedirectedToThePaymentRequestFailedScreen() {
        assertThat(transferMoneyPage.isPaymentRequestFailedScreenLoaded(), is(true));
    }

    @When("user clicks the 'Review Payment Details' button")
    public void userClickTheReviewPaymentDetailsButton() {
        transferMoneyPage.retryButtonClick();
    }

    @And("user enters data to 'Initiate Payment' form:")
    public void userEntersDataToInitiatePaymentForm(DataTable table) {
        Map<String, String> map = table.asMap(String.class, String.class);
        Map<String, String> normalized = new HashMap<>();

        if (map.containsKey("Payee Name") && notBlank(map.get("Payee Name"))) {
            String payeeName = normalizeTestValue(map.get("Payee Name"));
            transferMoneyPage.setPayeeName(payeeName);
            normalized.put("Payee Name", payeeName);
        } else if (!notBlank(map.get("Payee Name"))) {
            transferMoneyPage.getPayeeNameInput().click();
        }

        if (map.containsKey("Payee Account Number") && notBlank(map.get("Payee Account Number"))) {
            String payeeAccountNumber = normalizeTestValue(map.get("Payee Account Number"));
            transferMoneyPage.setPayeeAccountNumber(payeeAccountNumber);
            normalized.put("Payee Account Number", payeeAccountNumber);
        } else if (!notBlank(map.get("Payee Account Number"))) {
            transferMoneyPage.getPayeeAccountNumberInput().click();
        }

        if (map.containsKey("Payee Routing Number") && notBlank(map.get("Payee Routing Number"))) {
            String payeeRoutingNumber = normalizeTestValue(map.get("Payee Routing Number"));
            transferMoneyPage.setPayeeRoutingNumber(payeeRoutingNumber);
            normalized.put("Payee Routing Number", payeeRoutingNumber);
        } else if (!notBlank(map.get("Payee Routing Number"))) {
            transferMoneyPage.getPayeeRoutingNumberInput().click();
        }

        if (map.containsKey("Amount") && notBlank(map.get("Amount"))) {
            String amount = normalizeTestValue(map.get("Amount"));
            transferMoneyPage.setAmount(amount);
            normalized.put("Amount", amount);
        } else if (!notBlank(map.get("Amount"))) {
            transferMoneyPage.getAmountInput().click();
        }

        transferMoneyPage.tabButtonClick();
        scenarioContext.put(INITIATE_PAYMENT_FORM_DATA, normalized);
    }

    private static boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }

    private String normalizeTestValue(String value) {
        if (value == null) return null;
        return value.replace("<SPACE>", " ");
    }

    @SuppressWarnings("unchecked")
    @And("user sees the previously entered data displayed in the form")
    public void userSeesThePreviouslyEnteredDataDisplayedInTheForm() {
        Map<String, String> expected = scenarioContext.get(INITIATE_PAYMENT_FORM_DATA, Map.class);
        assertThat("Form data must be stored in scenarioContext", expected, is(notNullValue()));

        if (expected.containsKey("Payee Name")) {
            String actual = transferMoneyPage.getPayeeNameInputValue();
            assertThat("Payee Name mismatch", actual, is(expected.get("Payee Name")));
        }

        if (expected.containsKey("Payee Account Number")) {
            String actual = transferMoneyPage.getPayeeAccountNumberInputValue();
            assertThat("Payee Account Number mismatch", actual, is(expected.get("Payee Account Number")));
        }

        if (expected.containsKey("Payee Routing Number")) {
            String actual = transferMoneyPage.getPayeeRoutingNumberInputValue();
            assertThat("Payee Routing Number mismatch", actual, is(expected.get("Payee Routing Number")));
        }

        if (expected.containsKey("Amount")) {
            String actual = transferMoneyPage.getAmountInputValue();
            assertThat("Amount mismatch", actual, is(expected.get("Amount")));
        }
    }

    @And("user sees the success icon")
    public void userSeesTheSuccessIcon() {
        assertThat(transferMoneyPage.isSuccessIconVisible(), is(true));
    }

    @And("user sees the back button with icon")
    public void userSeesTheBackButtonWithIcon() {
        assertThat(transferMoneyPage.isBackToFormButtonVisible(), is(true));
        assertThat(transferMoneyPage.isBackToFormButtonIconVisible(), is(true));
    }

    @When("user clicks the back button")
    public void userClicksTheBackButton() {
        transferMoneyPage.backToFormButtonClick();
    }

    @When("user clicks the 'Cancel' button on 'Initiate Payment' form")
    public void userClicksTheCancelButtonOnInitiatePaymentForm() {
        transferMoneyPage.cancelButtonClick();
    }

    @And("user saves transaction id from 'transactions' response")
    public void userSavesTransactionIdFromTransactionsResponse() {
        Response response = transferMoneyPage.waitForLastTransactionsResponse(3000);

        assertThat("transactions response must be captured", response, notNullValue());

        String body = response.text();
        String id = JsonPath.from(body).getString("id");

        assertThat("transactions response must contain id", id, not(emptyOrNullString()));

        scenarioContext.put(TRANSACTION_ID, id);
    }

    @And("the transaction is saved in the database")
    public void theTransactionIsSavedInTheDatabase() {
        String idString = scenarioContext.require(TRANSACTION_ID, String.class);

        assertThat("Transaction id must be stored in scenarioContext",
                idString, not(emptyOrNullString()));

        UUID transactionId = UUID.fromString(idString);
        Optional<Transaction> transactionExists = transactionRepository.findById(transactionId);
        assertThat("Transaction with id " + transactionId + " must exist in DB",
                transactionExists.isPresent(), is(true));
    }

    @Then("field {string} shows error {string} on the 'Initiate Payment' form:")
    public void fieldShowsErrorInitiatePaymentPage(String fieldLabel, String expectedError) {
        String actualError = transferMoneyPage.getErrorText(fieldLabel);

        assertThat("Error message for field '" + fieldLabel + "'",
                actualError, is(expectedError));
    }
}