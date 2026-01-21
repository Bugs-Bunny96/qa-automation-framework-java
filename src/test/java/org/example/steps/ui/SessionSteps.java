package org.example.steps.ui;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.example.browser.BrowserFactory;
import org.example.context.ScenarioContext;
import org.example.util.AuthSessionVerifier;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class SessionSteps {

    private final ScenarioContext scenarioContext;

    public SessionSteps(ScenarioContext scenarioContext) {
        this.scenarioContext = scenarioContext;
    }

    @Then("the session is absent")
    public void theSessionIsAbsent() {
        Page page = scenarioContext.getPage();
        boolean authenticated = AuthSessionVerifier.isAuthenticated(page);
        assertFalse(authenticated,
                "Expected NO active session, but auth artifacts (cookies/local/session storage) are present.");
    }

    @When("user opens a new browser session")
    public void userOpensANewBrowserSession() {
        BrowserContext oldCtx = BrowserFactory.getInstance().getNewContext();
        Browser browser = oldCtx.browser();

        BrowserContext fresh = browser.newContext();
        Page freshPage = fresh.newPage();
        freshPage.waitForLoadState(LoadState.DOMCONTENTLOADED);

        scenarioContext.setBrowserContext(fresh);
        scenarioContext.setPage(freshPage);

        try {
            oldCtx.close();
        } catch (Exception ignored) {
        }
    }

//TODO
//    @Then("user navigates to welcome page in new browser")
//    public void navigateToNewPage() {
//       page.navigate(baseUiUrl() + WELCOME_PAGE_URL);
//    }

//TODO
//    @Then("the session is not restored for new browser")
//    public void theSessionIsNotRestoredForNewBrowser() {
//        boolean authenticated = AuthSessionVerifier.isAuthenticated(page);
//        assertFalse(authenticated,
//                "Expected session NOT to be restored in a fresh browser session, but auth artifacts were found.");
//    }

    @Then("the session is not restored")
    public void theSessionIsNotRestored() {
        Page page = scenarioContext.getPage();
        boolean authenticated = AuthSessionVerifier.isAuthenticated(page);
        assertFalse(authenticated,
                "Expected session NOT to be restored in a fresh browser session, but auth artifacts were found.");
    }
}