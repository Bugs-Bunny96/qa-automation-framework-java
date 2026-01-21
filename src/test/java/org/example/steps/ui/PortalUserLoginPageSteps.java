package org.example.steps.ui;

import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.example.context.ScenarioContext;
import org.example.pages.PortalUserLoginPage;
import org.example.utils.TestUtils;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.example.config.ConfigManager.getInstance;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PortalUserLoginPageSteps {
    private final ScenarioContext scenarioContext;
    private final PortalUserLoginPage portalUserLoginPage;

    public PortalUserLoginPageSteps(ScenarioContext scenarioContext) {
        this.scenarioContext = scenarioContext;
        this.portalUserLoginPage = new PortalUserLoginPage(scenarioContext.getPage());
    }

    @When("user refreshes the page")
    public void userRefreshesThePage() {
        portalUserLoginPage.refreshPage();
    }

    @And("user remains on the 'Portal User Login' page")
    public void theUserRemainsOnTheLoginPage() {
        assertTrue(portalUserLoginPage.isPortalUserLoginPageLoaded(),
                "Portal User Login page didn't finish loading (missing key elements).");
    }

    @And("the 'Portal User Login' page is open")
    public void thePortalLoginPageIsOpen() {
        portalUserLoginPage.openPortalUserLoginPage();
        portalUserLoginPage.waitForPageToBeLoaded();
    }

    @Then("user sees inline error {string} in red")
    public void userSeesInlineErrorInRed(String expected) {
        assertThat(portalUserLoginPage.isLoginInlineErrorVisible(), is(true));
        var inlineError = portalUserLoginPage.getLoginInlineError();
        assertThat(inlineError).hasText(expected, new LocatorAssertions.HasTextOptions()
                .setTimeout(getInstance().playwrightTimeoutMs()));
        assertThat(inlineError).hasCSS("color", "rgb(201, 36, 36)");
    }

    @Then("user does not see inline error")
    public void userDoesNotSeeInlineError() {
        assertThat(portalUserLoginPage.isInlineErrorTextEmpty(), is(true));
    }

    @And("the Email field is empty")
    public void theEmailFieldIsEmpty() {
        assertEquals("", portalUserLoginPage.getEmailInputValue(), "Email field should be empty after refresh");
    }

    @And("the Password field is empty")
    public void thePasswordFieldIsEmpty() {
        assertEquals("", portalUserLoginPage.getPasswordInputValue(), "Password field should be empty after refresh");
    }

    @When("user enters Email {string} and Password {string}")
    public void userEntersEmailAndPassword(String email, String password) {
        portalUserLoginPage.fillEmail(email);
        portalUserLoginPage.fillPassword(password);
    }

    @Then("the 'Log In' button should be enabled")
    public void loginButtonShouldBeEnabled() {
        assertThat(portalUserLoginPage.isLoginButtonEnabled(), is(true));
    }

    @Then("the 'Log In' button should be disabled")
    public void loginButtonShouldBeDisabled() {
        assertThat(portalUserLoginPage.isLoginButtonEnabled(), is(false));
    }

    @And("user submits the 'Log In' form")
    public void userSubmitsTheForm() {
        portalUserLoginPage.submitLoginForm();
    }

    @Given("user is logged in with email {string} and password {string}")
    public void theUserIsLoggedInAsEmailWithPassword(String email, String password) {
        portalUserLoginPage.fillEmail(email);
        portalUserLoginPage.fillPassword(password);
        portalUserLoginPage.submitLoginForm();
    }

    @Then("user is redirected to the Operational Portal User Login Page")
    public void userIsRedirectedToTheOperationalPortalUserLoginPage() {
        portalUserLoginPage.waitForPageToBeLoaded();
        assertThat(portalUserLoginPage.isPortalUserLoginPageLoaded(), is(true));
    }

    @And("user sees the input field labeled as {string} with placeholder {string} on Operational Portal User Login Page")
    public void userSeesTheInputFieldLabeledAsWithPlaceholderOnOperationalPortalUserLoginPage(String label, String expectedPlaceholder) {
        portalUserLoginPage.waitForPageToBeLoaded();

        String actualPlaceholder = TestUtils.getPlaceholderByLabel(portalUserLoginPage.getPortalLoginFormFields(), label);
        assertThat(actualPlaceholder)
                .as("Placeholder for label: " + label)
                .isEqualToIgnoringCase(expectedPlaceholder);
    }

    @And("user sees the banking image on Operational Portal User Login Page")
    public void userSeesTheBankingImageOnOperationalPortalUserLoginPage() {
        assertTrue(portalUserLoginPage.isAuthenticationImageVisible(), "Authentication image is not visible");
    }

    @And("user sees the Log in button labeled as {string} on Operational Portal User Login Page")
    public void userSeesTheLogInButtonLabeledAsOnOperationalPortalUserLoginPage(String buttonText) {
        assertThat(portalUserLoginPage.isLoginButtonVisible(), is(true));
        assertEquals(buttonText, portalUserLoginPage.loginButtonTextContent(), "Log In button text does not match");
    }

    @And("user sees the title {string} on Operational Portal User Login Page")
    public void userSeesTheTitleOnOperationalPortalUserLoginPage(String label) {
        assertThat(portalUserLoginPage.isPortalTitleVisible(), is(true));
        assertEquals(label, portalUserLoginPage.portalTitleTextContent(), "Prompt text does not match");
    }

    @And("user sees the prompt {string} on Operational Portal User Login Page")
    public void userSeesThePromptOnOperationalPortalUserLoginPage(String label) {
        assertThat(portalUserLoginPage.isPortalSubtitleVisible(), is(true));
        assertEquals(label, portalUserLoginPage.portalSubtitleTextContent(), "Prompt text does not match");
    }
}
