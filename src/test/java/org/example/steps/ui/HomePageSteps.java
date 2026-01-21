package org.example.steps.ui;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.example.context.ScenarioContext;
import org.example.pages.BlankPage;
import org.example.pages.HomePage;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HomePageSteps {
    private final ScenarioContext scenarioContext;
    private final HomePage homePage;
    private final BlankPage blankPage;

    public HomePageSteps(ScenarioContext scenarioContext) {
        this.scenarioContext = scenarioContext;
        this.homePage = new HomePage(scenarioContext.getPage());
        this.blankPage = new BlankPage(scenarioContext.getPage());
    }

    @Given("user enters the Home page")
    public void userEntersTheHomePage() {
        homePage.openHomePage();
    }

    @Then("user sees the prompt {string}")
    @And("the text {string} is visible")
    public void userSeesThePrompt(String label) {
        assertThat(homePage.isChooseYourRoleLabelVisible(), is(true));
        assertEquals(label, homePage.chooseYourRoleLabelTextContent(), "Prompt text does not match");
    }

    @And("user sees the Customer button labeled as {string}")
    public void userSeesTheCustomerButtonLabeledAs(String buttonText) {
        assertThat(homePage.isCustomerButtonVisible(), is(true));
        assertEquals(buttonText, homePage.customerButtonTextContent(), "Customer button text does not match");
    }

    @And("user sees the Portal User button labeled as {string}")
    public void userSeesThePortalUserButtonLabeledAs(String buttonText) {
        assertThat(homePage.isPortalUserButtonVisible(), is(true));
        assertEquals(buttonText, homePage.portalUserButtonTextContent(), "Portal User button text does not match");
    }

    @And("user sees the Confirm button labeled as {string}")
    public void userSeesTheConfirmButtonLabeledAs(String buttonText) {
        assertThat(homePage.isConfirmButtonVisible(), is(true));
        assertEquals(buttonText, homePage.confirmButtonTextContent(), "Confirm button text does not match");
    }

    @When("user presses the 'Customer' button")
    public void userPressesCustomerButton() {
        homePage.customerButtonClick();
    }

    @When("user presses the 'Portal User' button")
    public void userPressesPortalUserButton() {
        homePage.portalUserButtonClick();
    }

    @And("user presses the 'Confirm' button")
    public void userPressesConfirmButton() {
        homePage.submit();
    }

    @Then("user remains on the 'Home' page")
    @Then("user is redirected to the 'Home' page")
    public void userIsRedirectedToTheHomePage() {
        assertTrue(homePage.isHomePageLoaded(), "Home page didn't finish loading (missing key elements).");
    }

    @Then("user is redirected to the 'Blank' page")
    public void userIsRedirectedToTheBlankPage() {
        assertThat(blankPage.isBlankPageLoaded(), is(true));
    }

    @When("user presses the browser 'Back' button")
    public void userPressTheBrowserBackButton() {
        homePage.browserBack();
    }
}
