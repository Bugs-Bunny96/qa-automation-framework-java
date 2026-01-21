package org.example.steps.ui;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.example.context.ScenarioContext;
import org.example.pages.CustomerLoginPage;
import org.example.utils.TestUtils;
import org.hamcrest.MatcherAssert;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;
import static org.example.config.ConfigManager.getInstance;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CustomerLoginPageSteps {

    private final ScenarioContext scenarioContext;
    private final CustomerLoginPage customerLoginPage;

    public CustomerLoginPageSteps(ScenarioContext scenarioContext) {
        this.scenarioContext = scenarioContext;
        this.customerLoginPage = new CustomerLoginPage(scenarioContext.getPage());
    }

    @Then("user is redirected to the Customer Login Page")
    public void userIsRedirectedToTheCustomerLoginPage() {
        customerLoginPage.waitForPageToBeLoaded();
        assertTrue(customerLoginPage.validateCustomerLoginPageUrl());
    }

    @And("user sees the title {string} on Customer Page")
    public void userSeesTheTitleOnCustomerPage(String label) {
        assertTrue(customerLoginPage.getCustomerLoginSubtitle().isVisible());
        assertEquals(label, customerLoginPage.getCustomerLoginTitle().innerText().trim(), "Prompt text does not match");
    }

    @And("user sees the prompt {string} on Customer Login Page")
    public void userSeesThePromptOnCustomerLoginPage(String label) {
        assertTrue(customerLoginPage.getCustomerLoginSubtitle().isVisible());
        assertEquals(label, customerLoginPage.getCustomerLoginSubtitle().innerText().trim(), "Prompt text does not match");
    }

    @And("user sees the input field labeled as {string} with placeholder {string} on Customer Login Page")
    public void userSeesTheInputFieldWithPlaceholder(String label, String expectedPlaceholder) {
        customerLoginPage.waitForPageToBeLoaded();
        String actualPlaceholder = TestUtils.getPlaceholderByLabel(customerLoginPage.getCustomerLoginFormFields(), label);

        assertThat(actualPlaceholder)
                .as("Placeholder for label: " + label)
                .isEqualToIgnoringCase(expectedPlaceholder);
    }

    @And("user sees the Log in button labeled as {string} on Customer Login Page")
    public void userSeesTheLogInButtonLabeledAsOnCustomerLoginPage(String buttonText) {
        assertTrue(customerLoginPage.getLogInButton().isVisible(), "Log In button is not visible");
        assertEquals(buttonText, customerLoginPage.getLogInButton().innerText().trim(), "Log In button text does not match");
    }

    @And("user sees the banking image on Customer Login Page")
    public void userSeesTheBankingImageOnCustomerLoginPage() {
        assertTrue(customerLoginPage.getAuthenticationImage().isVisible());
    }

    @Given("the 'Banking Platform Login' page is open")
    public void theBankingPlatformLoginPageIsOpen() {
        customerLoginPage.openCustomerLoginPage();
        assertTrue(customerLoginPage.isCustomerLoginPageLoaded());
    }

    @When("user enters Account Name {string}, Account Number {string}, and Routing Number {string}")
    public void userEntersAccountNameAccountNumberAndRoutingNumber(String accountName, String accountNumber, String routingNumber) {
        customerLoginPage.fillAccountName(accountName);
        customerLoginPage.fillAccountNumber(accountNumber);
        customerLoginPage.fillRoutingNumber(routingNumber);
    }

    @Then("the 'Log In' button should be {string}")
    public void theLogInButtonShouldBe(String buttonState) {
        boolean isButtonEnabled = customerLoginPage.LogInButtonIsEnabled();

        if (buttonState.equalsIgnoreCase("enabled")) {
            assertThat(isButtonEnabled)
                    .as("Expected the 'Log In' button to be enabled, but it was disabled.")
                    .isTrue();
        } else if (buttonState.equalsIgnoreCase("disabled")) {
            assertThat(isButtonEnabled)
                    .as("Expected the 'Log In' button to be disabled, but it was enabled.")
                    .isFalse();

        } else {
            throw new IllegalArgumentException("Unexpected button state: " + buttonState);
        }

    }

    @And("user submits the 'Customer Log In' form")
    public void userSubmitsTheCustomerLogInForm() {
        customerLoginPage.submitCustomerLoginForm();
    }

    @Then("user sees Account Name field error {string}")
    public void userSeesAccountNameFieldError(String expected) {
        assertEquals(expected, customerLoginPage.accountNameErrorText());
    }

    @And("user sees Account Number field error {string}")
    public void userSeesAccountNumberFieldError(String expected) {
        assertEquals(expected, customerLoginPage.accountNumberErrorText());
    }

    @And("user sees Routing Number field error {string}")
    public void userSeesRoutingNumberFieldError(String expected) {
        assertEquals(expected, customerLoginPage.routingNumberErrorText());
    }

    @Then("user sees inline error {string}")
    public void userSeesInlineError(String expected) {
        Locator error = customerLoginPage.getLoginInlineError();

        assertThat(error).hasText(expected, new LocatorAssertions.HasTextOptions()
                .setTimeout(getInstance().playwrightTimeoutMs()));
    }

    @And("user remains on the 'Banking Platform Login' page")
    public void userRemainsOnTheBankingPlatformLoginPage() {
        assertTrue(customerLoginPage.isCustomerLoginPageLoaded(),
                "Customer Login page didn't finish loading (missing key elements).");
    }

    @Then("user does not see inline error on the Customer Login page")
    public void userDoesNotSeeInlineErrorOnTheCustomerLoginPage() {
        MatcherAssert.assertThat(customerLoginPage.isInlineErrorTextEmpty(), is(true));
    }

    @And("Account Name field is empty")
    public void accountNameFieldIsEmpty() {
        assertEquals("", customerLoginPage.getAccountNameInputValue(),
                "Account Name field should be empty after refresh");
    }

    @And("Account Number field is empty")
    public void accountNumberFieldIsEmpty() {
        assertEquals("", customerLoginPage.getAccountNumberInputValue(),
                "Account Number field should be empty after refresh");
    }

    @And("Routing Number field is empty")
    public void routingNumberFieldIsEmpty() {
        assertEquals("", customerLoginPage.getRoutingNumberInputValue(),
                "Routing Number field should be empty after refresh");
    }

    @Given("user is logged in with Account Name {string}, Account Number {string}, and Routing Number {string}")
    public void theUserIsLoggedInWithAccountNameAccountNumberAndRoutingNumber(String accountName, String accountNumber, String routingNumber) {
        customerLoginPage.fillAccountName(accountName);
        customerLoginPage.fillAccountNumber(accountNumber);
        customerLoginPage.fillRoutingNumber(routingNumber);
        customerLoginPage.submitCustomerLoginForm();
    }
}
